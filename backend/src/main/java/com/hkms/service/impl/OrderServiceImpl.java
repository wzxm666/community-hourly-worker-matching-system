package com.hkms.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hkms.common.BizException;
import com.hkms.common.BizMessages;
import com.hkms.common.ErrorCode;
import com.hkms.common.PageResult;
import com.hkms.common.UserContext;
import com.hkms.config.HkProperties;
import com.hkms.dto.OrderActionDto;
import com.hkms.dto.OrderCancelDto;
import com.hkms.dto.OrderCreateDto;
import com.hkms.dto.OrderQueryDto;
import com.hkms.entity.Demand;
import com.hkms.entity.DemandSkill;
import com.hkms.entity.ServiceOrder;
import com.hkms.entity.Skill;
import com.hkms.entity.SysUser;
import com.hkms.entity.WorkerProfile;
import com.hkms.mapper.DemandMapper;
import com.hkms.mapper.DemandSkillMapper;
import com.hkms.mapper.ServiceOrderMapper;
import com.hkms.mapper.SkillMapper;
import com.hkms.mapper.SysUserMapper;
import com.hkms.mapper.WorkerProfileMapper;
import com.hkms.mq.RankMessageProducer;
import com.hkms.service.OrderService;
import com.hkms.vo.OrderCancelVo;
import com.hkms.vo.OrderCreateVo;
import com.hkms.vo.OrderFinishVo;
import com.hkms.vo.OrderVo;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 订单业务实现
 * <p>
 * 状态机（和前端字典一一对应）：
 * 1 待支付 → 2 待服务（支付成功后）→ 3 服务中（钟点工点开始）→ 4 已完成（居民确认或钟点工提交）
 * 1/2 → 5 已取消（未付款取消）；1/2 → 6 退款中（已付款取消，退款为模拟）
 * <p>
 * 金额规则：金额 = 主技能单价 × 时长；平台抽成 10%；钟点工实收 = 金额 - 抽成。
 * 所有"抢状态"的地方都用条件更新（update ... where status = 旧值），
 * 如果影响行数是 0，说明已经被别人改过了，直接提示，避免两个人同时操作出脏数据。
 */
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final ServiceOrderMapper orderMapper;
    private final DemandMapper demandMapper;
    private final DemandSkillMapper demandSkillMapper;
    private final SkillMapper skillMapper;
    private final SysUserMapper sysUserMapper;
    private final WorkerProfileMapper workerProfileMapper;
    private final HkProperties properties;
    private final RankMessageProducer rankMessageProducer;

    private static final Map<Integer, String> ORDER_STATUS_TEXT = Map.of(
            1, "待支付",
            2, "待服务",
            3, "服务中",
            4, "已完成",
            5, "已取消",
            6, "退款中"
    );

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("yyyyMMdd");

    /** ---------------- 居民下单 ---------------- */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderCreateVo create(OrderCreateDto dto) {
        Long userId = UserContext.userId();

        // 1. 需求必须是自己的，而且还在"待推荐"状态
        Demand demand = demandMapper.selectById(dto.getDemandId());
        if (demand == null || !userId.equals(demand.getResidentId())) {
            throw new BizException(ErrorCode.PARAM_ERROR, BizMessages.DEMAND_NOT_FOUND);
        }
        if (!Integer.valueOf(0).equals(demand.getStatus())) {
            throw new BizException(ErrorCode.DEMAND_STATUS_ERROR, BizMessages.DEMAND_NOT_PENDING);
        }

        // 2. 一条需求只能生成一个订单（数据库也有唯一键兜底）
        Long exists = orderMapper.selectCount(Wrappers.<ServiceOrder>lambdaQuery()
                .eq(ServiceOrder::getDemandId, demand.getId()));
        if (exists != null && exists > 0) {
            throw new BizException(ErrorCode.ORDER_STATUS_ERROR, BizMessages.ORDER_ALREADY_EXISTS);
        }

        // 3. 钟点工必须存在且审核通过
        WorkerProfile worker = workerProfileMapper.selectById(dto.getWorkerId());
        if (worker == null || !Integer.valueOf(1).equals(worker.getAuditStatus())) {
            throw new BizException(ErrorCode.QUALIFICATION_INVALID, BizMessages.WORKER_QUALIFICATION_INVALID);
        }

        // 4. 抢需求状态：只有还是 0 才能改成 1，防止两个居民同时下单
        int rows = demandMapper.update(null, Wrappers.<Demand>lambdaUpdate()
                .eq(Demand::getId, demand.getId())
                .eq(Demand::getStatus, 0)
                .set(Demand::getStatus, 1));
        if (rows == 0) {
            throw new BizException(ErrorCode.DEMAND_STATUS_ERROR, BizMessages.DEMAND_TAKEN);
        }

        // 5. 生成订单
        ServiceOrder order = buildOrder(demand, worker);
        order.setAcceptTime(LocalDateTime.now());   // 居民主动邀请，视为立即接单
        orderMapper.insert(order);

        // 6. 单号带自增 ID，插完再补正式单号
        String orderNo = "DD" + LocalDate.now().format(DAY) + String.format("%04d", order.getId());
        order.setOrderNo(orderNo);
        orderMapper.updateById(order);

        OrderCreateVo vo = new OrderCreateVo();
        vo.setOrderNo(orderNo);
        vo.setOrderId(order.getId());
        vo.setAmount(order.getAmount());
        vo.setPlatformFee(order.getPlatformFee());
        vo.setWorkerIncome(order.getWorkerIncome());
        vo.setOrderStatus(order.getOrderStatus());
        return vo;
    }

    /** ---------------- 我的订单 ---------------- */
    @Override
    public PageResult<OrderVo> pageMine(OrderQueryDto query) {
        Long userId = UserContext.userId();
        String role = UserContext.roleCode();

        int pageNum = Math.max(query.getPageNum() == null ? 1 : query.getPageNum(), 1);
        int pageSize = Math.min(Math.max(query.getPageSize() == null ? 10 : query.getPageSize(), 1), 100);

        // 居民看自己下的单，钟点工看自己接的单，用同一个接口靠角色区分
        Long workerId = null;
        if ("WORKER".equals(role)) {
            WorkerProfile profile = findWorkerByUserId(userId);
            if (profile == null) {
                return PageResult.of(List.of(), 0, pageNum, pageSize);
            }
            workerId = profile.getId();
        }

        boolean isWorker = workerId != null;
        Page<ServiceOrder> page = orderMapper.selectPage(new Page<>(pageNum, pageSize),
                Wrappers.<ServiceOrder>lambdaQuery()
                        .eq(!isWorker, ServiceOrder::getResidentId, userId)
                        .eq(isWorker, ServiceOrder::getWorkerId, workerId)
                        .eq(query.getOrderStatus() != null, ServiceOrder::getOrderStatus, query.getOrderStatus())
                        .orderByDesc(ServiceOrder::getId));

        List<ServiceOrder> records = page.getRecords();
        if (records.isEmpty()) {
            return PageResult.of(List.of(), page.getTotal(), pageNum, pageSize);
        }

        // 批量把技能名和双方昵称查出来，避免一条条查
        Map<Long, String> skillNameMap = skillNameMap(records.stream()
                .map(ServiceOrder::getSkillId).filter(id -> id != null).distinct().toList());

        List<Long> workerIds = records.stream().map(ServiceOrder::getWorkerId).distinct().toList();
        Map<Long, Long> userIdByWorker = workerProfileMapper.selectBatchIds(workerIds).stream()
                .collect(Collectors.toMap(WorkerProfile::getId, WorkerProfile::getUserId, (a, b) -> a));

        List<Long> userIds = new ArrayList<>(records.stream().map(ServiceOrder::getResidentId).toList());
        userIds.addAll(userIdByWorker.values());
        Map<Long, SysUser> userMap = sysUserMapper.selectBatchIds(userIds.stream().distinct().toList())
                .stream().collect(Collectors.toMap(SysUser::getId, u -> u, (a, b) -> a));

        List<OrderVo> list = new ArrayList<>();
        for (ServiceOrder o : records) {
            OrderVo vo = new OrderVo();
            // 同名字段一次拷完：orderNo / demandId / workerId / serviceStart / serviceEnd /
            // amount / platformFee / workerIncome / payStatus / orderStatus / createdAt
            BeanUtils.copyProperties(o, vo);

            // 只剩名字对不上、或要关联别的表/字典的字段需要手写
            vo.setOrderId(o.getId());                                       // 实体叫 id，VO 叫 orderId
            vo.setSkillName(skillNameMap.get(o.getSkillId()));               // 关联技能表
            vo.setStatusText(ORDER_STATUS_TEXT.getOrDefault(o.getOrderStatus(), "")); // 查状态字典

            Long workerUserId = userIdByWorker.get(o.getWorkerId());
            SysUser workerUser = workerUserId == null ? null : userMap.get(workerUserId);
            if (workerUser != null) {
                vo.setWorkerNickname(workerUser.getNickname());
            }
            SysUser residentUser = userMap.get(o.getResidentId());
            if (residentUser != null) {
                vo.setResidentNickname(residentUser.getNickname());
            }
            list.add(vo);
        }
        return PageResult.of(list, page.getTotal(), pageNum, pageSize);
    }

    /** ---------------- 居民取消 ---------------- */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderCancelVo cancel(Long orderId, OrderCancelDto dto) {
        Long userId = UserContext.userId();

        ServiceOrder order = orderMapper.selectById(orderId);
        if (order == null || !userId.equals(order.getResidentId())) {
            throw new BizException(ErrorCode.PARAM_ERROR, BizMessages.ORDER_NOT_FOUND);
        }
        // 只有"待支付""待服务"可以取消，服务中之后再取消要走投诉/退款流程
        if (!Integer.valueOf(1).equals(order.getOrderStatus())
                && !Integer.valueOf(2).equals(order.getOrderStatus())) {
            throw new BizException(ErrorCode.ORDER_STATUS_ERROR, BizMessages.ORDER_CANCEL_DENIED);
        }

        // 付过钱 → 进入退款中；没付钱 → 直接已取消
        int newStatus = Integer.valueOf(1).equals(order.getPayStatus()) ? 6 : 5;
        int rows = orderMapper.update(null, Wrappers.<ServiceOrder>lambdaUpdate()
                .eq(ServiceOrder::getId, orderId)
                .in(ServiceOrder::getOrderStatus, 1, 2)
                .set(ServiceOrder::getOrderStatus, newStatus)
                .set(ServiceOrder::getCancelBy, 1)
                .set(ServiceOrder::getCancelReason, dto.getCancelReason()));
        if (rows == 0) {
            throw new BizException(ErrorCode.ORDER_STATUS_ERROR, BizMessages.ORDER_STATUS_CHANGED);
        }

        // 需求退回待推荐，居民还可以重新选人
        demandMapper.update(null, Wrappers.<Demand>lambdaUpdate()
                .eq(Demand::getId, order.getDemandId())
                .set(Demand::getStatus, 0));

        OrderCancelVo vo = new OrderCancelVo();
        vo.setOrderStatus(newStatus);
        vo.setCancelBy(1);
        vo.setCancelReason(dto.getCancelReason());
        return vo;
    }

    /** ---------------- 居民确认完成 ---------------- */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderFinishVo finish(Long orderId) {
        Long userId = UserContext.userId();

        ServiceOrder order = orderMapper.selectById(orderId);
        if (order == null || !userId.equals(order.getResidentId())) {
            throw new BizException(ErrorCode.PARAM_ERROR, BizMessages.ORDER_NOT_FOUND);
        }
        if (!Integer.valueOf(2).equals(order.getOrderStatus())
                && !Integer.valueOf(3).equals(order.getOrderStatus())) {
            throw new BizException(ErrorCode.ORDER_STATUS_ERROR, BizMessages.ORDER_FINISH_DENIED);
        }

        LocalDateTime now = LocalDateTime.now();
        int rows = orderMapper.update(null, Wrappers.<ServiceOrder>lambdaUpdate()
                .eq(ServiceOrder::getId, orderId)
                .in(ServiceOrder::getOrderStatus, 2, 3)
                .set(ServiceOrder::getOrderStatus, 4)
                .set(ServiceOrder::getFinishTime, now));
        if (rows == 0) {
            throw new BizException(ErrorCode.ORDER_STATUS_ERROR, BizMessages.ORDER_STATUS_CHANGED);
        }
        completeDemand(order.getDemandId());
        addWorkerOrderCount(order.getWorkerId());
        // 订单完成，完成单数变了 → 发消息给队列，异步刷新排行榜（事务提交后才发）
        rankMessageProducer.sendAfterCommit(order.getWorkerId(), "FINISH");

        OrderFinishVo vo = new OrderFinishVo();
        vo.setOrderStatus(4);
        vo.setFinishTime(now);
        return vo;
    }

    /** ---------------- 钟点工接单 ---------------- */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> accept(Long demandId) {
        Long userId = UserContext.userId();

        WorkerProfile worker = findWorkerByUserId(userId);
        if (worker == null || !Integer.valueOf(1).equals(worker.getAuditStatus())) {
            throw new BizException(ErrorCode.QUALIFICATION_INVALID, BizMessages.WORKER_NOT_APPROVED);
        }

        Demand demand = demandMapper.selectById(demandId);
        if (demand == null) {
            throw new BizException(ErrorCode.PARAM_ERROR, BizMessages.DEMAND_NOT_FOUND);
        }
        if (!Integer.valueOf(0).equals(demand.getStatus())) {
            throw new BizException(ErrorCode.DEMAND_STATUS_ERROR, BizMessages.DEMAND_TAKEN);
        }

        // 条件更新抢单：只有状态还是 0 才能抢到
        int rows = demandMapper.update(null, Wrappers.<Demand>lambdaUpdate()
                .eq(Demand::getId, demandId)
                .eq(Demand::getStatus, 0)
                .set(Demand::getStatus, 1));
        if (rows == 0) {
            throw new BizException(ErrorCode.DEMAND_STATUS_ERROR, BizMessages.DEMAND_TAKEN);
        }

        ServiceOrder order = buildOrder(demand, worker);
        order.setAcceptTime(LocalDateTime.now());
        orderMapper.insert(order);

        String orderNo = "DD" + LocalDate.now().format(DAY) + String.format("%04d", order.getId());
        order.setOrderNo(orderNo);
        orderMapper.updateById(order);

        // 接单次数 +1，用于计算接单率（这里简单地按"已接单数"统计）
        Map<String, Object> result = new HashMap<>();
        result.put("orderId", order.getId());
        result.put("orderNo", orderNo);
        result.put("amount", order.getAmount());
        result.put("orderStatus", order.getOrderStatus());
        return result;
    }

    /** ---------------- 钟点工推进状态 ---------------- */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderFinishVo changeStatus(Long orderId, OrderActionDto dto) {
        Long userId = UserContext.userId();

        WorkerProfile worker = findWorkerByUserId(userId);
        if (worker == null) {
            throw new BizException(ErrorCode.FORBIDDEN, BizMessages.NOT_WORKER);
        }

        ServiceOrder order = orderMapper.selectById(orderId);
        if (order == null || !worker.getId().equals(order.getWorkerId())) {
            throw new BizException(ErrorCode.PARAM_ERROR, BizMessages.ORDER_NOT_FOUND);
        }

        LocalDateTime now = LocalDateTime.now();
        if ("START".equals(dto.getAction())) {
            // 待服务 → 服务中
            int rows = orderMapper.update(null, Wrappers.<ServiceOrder>lambdaUpdate()
                    .eq(ServiceOrder::getId, orderId)
                    .eq(ServiceOrder::getOrderStatus, 2)
                    .set(ServiceOrder::getOrderStatus, 3));
            if (rows == 0) {
                throw new BizException(ErrorCode.ORDER_STATUS_ERROR, BizMessages.ORDER_START_DENIED);
            }
            demandMapper.update(null, Wrappers.<Demand>lambdaUpdate()
                    .eq(Demand::getId, order.getDemandId())
                    .set(Demand::getStatus, 2));
        } else {
            // 服务中 → 已完成（钟点工提交完成，居民也可以自己点确认）
            int rows = orderMapper.update(null, Wrappers.<ServiceOrder>lambdaUpdate()
                    .eq(ServiceOrder::getId, orderId)
                    .eq(ServiceOrder::getOrderStatus, 3)
                    .set(ServiceOrder::getOrderStatus, 4)
                    .set(ServiceOrder::getFinishTime, now));
            if (rows == 0) {
                throw new BizException(ErrorCode.ORDER_STATUS_ERROR, BizMessages.ORDER_COMPLETE_DENIED);
            }
            completeDemand(order.getDemandId());
            addWorkerOrderCount(order.getWorkerId());
            // 钟点工提交完成，完成单数变了 → 发消息给队列，异步刷新排行榜
            rankMessageProducer.sendAfterCommit(order.getWorkerId(), "FINISH");
        }

        OrderFinishVo vo = new OrderFinishVo();
        boolean start = "START".equals(dto.getAction());
        vo.setOrderStatus(start ? 3 : 4);
        // 只有"提交完成"才有完成时间，开始服务时这个字段留空
        vo.setFinishTime(start ? null : now);
        return vo;
    }

    // ================== 私有工具方法 ==================

    /**
     * 组装一条订单：主技能取需求里 ID 最小的那个技能，用它算钱。
     * 金额 = 单价 × 时长；平台抽成按配置比例；实收 = 金额 - 抽成。
     */
    private ServiceOrder buildOrder(Demand demand, WorkerProfile worker) {
        Long skillId = demandSkillMapper.selectList(Wrappers.<DemandSkill>lambdaQuery()
                        .eq(DemandSkill::getDemandId, demand.getId()))
                .stream().map(DemandSkill::getSkillId).min(Long::compareTo)
                .orElseThrow(() -> new BizException(ErrorCode.PARAM_ERROR, BizMessages.DEMAND_NO_SKILL));

        Skill skill = skillMapper.selectById(skillId);
        BigDecimal price = skill == null || skill.getBasePrice() == null
                ? new BigDecimal("50") : skill.getBasePrice();

        BigDecimal amount = price.multiply(demand.getDurationHours()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal rate = BigDecimal.valueOf(properties.getOrder().getPlatformRate());
        BigDecimal fee = amount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
        BigDecimal income = amount.subtract(fee);

        ServiceOrder order = new ServiceOrder();
        order.setOrderNo("TMP" + System.nanoTime());
        order.setDemandId(demand.getId());
        order.setResidentId(demand.getResidentId());
        order.setWorkerId(worker.getId());
        order.setSkillId(skillId);
        order.setServiceStart(demand.getServiceStart());
        order.setServiceEnd(demand.getServiceEnd());
        order.setAmount(amount);
        order.setPlatformFee(fee);
        order.setWorkerIncome(income);
        order.setPayStatus(0);
        order.setOrderStatus(1);        // 下单后先等居民支付
        return order;
    }

    /** 订单完成后，需求也标记完成 */
    private void completeDemand(Long demandId) {
        demandMapper.update(null, Wrappers.<Demand>lambdaUpdate()
                .eq(Demand::getId, demandId)
                .set(Demand::getStatus, 3));
    }

    /** 钟点工累计完成单数 +1（用 setSql 让数据库自己做加法，避免并发覆盖） */
    private void addWorkerOrderCount(Long workerId) {
        workerProfileMapper.update(null, Wrappers.<WorkerProfile>lambdaUpdate()
                .eq(WorkerProfile::getId, workerId)
                .setSql("order_count = order_count + 1"));
    }

    private WorkerProfile findWorkerByUserId(Long userId) {
        return workerProfileMapper.selectOne(Wrappers.<WorkerProfile>lambdaQuery()
                .eq(WorkerProfile::getUserId, userId)
                .last("limit 1"));
    }

    private Map<Long, String> skillNameMap(List<Long> skillIds) {
        if (skillIds.isEmpty()) {
            return Map.of();
        }
        return skillMapper.selectBatchIds(skillIds).stream()
                .collect(Collectors.toMap(Skill::getId, Skill::getName, (a, b) -> a));
    }
}
