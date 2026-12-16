package com.hkms.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hkms.common.BizException;
import com.hkms.common.BizMessages;
import com.hkms.common.ErrorCode;
import com.hkms.common.PageResult;
import com.hkms.common.UserContext;
import com.hkms.config.HkProperties;
import com.hkms.dto.DemandCreateDto;
import com.hkms.dto.DemandQueryDto;
import com.hkms.dto.HallQueryDto;
import com.hkms.entity.Demand;
import com.hkms.entity.DemandSkill;
import com.hkms.entity.ResidentAddress;
import com.hkms.entity.ServiceOrder;
import com.hkms.entity.Skill;
import com.hkms.entity.SysUser;
import com.hkms.entity.WorkerProfile;
import com.hkms.entity.WorkerSchedule;
import com.hkms.entity.WorkerSkill;
import com.hkms.mapper.DemandMapper;
import com.hkms.mapper.DemandSkillMapper;
import com.hkms.mapper.ResidentAddressMapper;
import com.hkms.mapper.ServiceOrderMapper;
import com.hkms.mapper.SkillMapper;
import com.hkms.mapper.SysUserMapper;
import com.hkms.mapper.WorkerProfileMapper;
import com.hkms.mapper.WorkerScheduleMapper;
import com.hkms.mapper.WorkerSkillMapper;
import com.hkms.service.DemandService;
import com.hkms.vo.CandidateListVo;
import com.hkms.vo.CandidateVo;
import com.hkms.vo.DemandCreateVo;
import com.hkms.vo.DemandVo;
import com.hkms.vo.HallDemandVo;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 居民需求业务实现
 * <p>
 * 这个类里有三个核心动作：
 * 1. 发布需求：校验时间、算时长、落库（demand + demand_skill）
 * 2. 我的需求：分页查自己发的需求，顺便把"技能名、地址文字"拼好
 * 3. 候选推荐：先按硬条件过滤，再按四个维度打分排序
 * <p>
 * 代码风格说明：为了让逻辑一眼能看懂，能在内存里拼的数据就不写复杂 SQL；
 * 演示数据量很小（几十条），全量取出再筛选完全够用。数据量大了再改成 SQL 过滤。
 */
@Service
@RequiredArgsConstructor
public class DemandServiceImpl implements DemandService {

    private final DemandMapper demandMapper;
    private final DemandSkillMapper demandSkillMapper;
    private final ServiceOrderMapper orderMapper;
    private final ResidentAddressMapper addressMapper;
    private final SkillMapper skillMapper;
    private final SysUserMapper sysUserMapper;
    private final WorkerProfileMapper workerProfileMapper;
    private final WorkerSkillMapper workerSkillMapper;
    private final WorkerScheduleMapper workerScheduleMapper;
    private final HkProperties properties;

    /** 需求状态文字，和前端 DemandList 页的字典一致 */
    private static final Map<Integer, String> DEMAND_STATUS_TEXT = Map.of(
            0, "待推荐",
            1, "已接单",
            2, "服务中",
            3, "已完成",
            4, "已取消",
            5, "已过期"
    );

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("yyyyMMdd");

    /** ---------------- 发布需求 ---------------- */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public DemandCreateVo create(DemandCreateDto dto) {
        Long userId = UserContext.userId();

        // 1. 基础校验：至少一个技能，且不超过配置上限（5 个）
        if (dto.getSkillIds() == null || dto.getSkillIds().isEmpty()) {
            throw new BizException(ErrorCode.PARAM_ERROR, BizMessages.SKILL_REQUIRED);
        }
        if (dto.getSkillIds().size() > properties.getMatch().getMaxSkillCount()) {
            throw new BizException(ErrorCode.PARAM_ERROR,
                    BizMessages.skillLimit(properties.getMatch().getMaxSkillCount()));
        }

        // 2. 时间校验：开始时间必须晚于现在，结束时间必须晚于开始时间
        LocalDateTime now = LocalDateTime.now();
        if (!dto.getServiceStart().isAfter(now)) {
            throw new BizException(ErrorCode.PARAM_ERROR, BizMessages.DEMAND_START_IN_PAST);
        }
        if (!dto.getServiceEnd().isAfter(dto.getServiceStart())) {
            throw new BizException(ErrorCode.PARAM_ERROR, BizMessages.DEMAND_END_BEFORE_START);
        }

        // 3. 地址必须是自己的：带 userId 查，查不到就说明不是本人的地址
        ResidentAddress address = addressMapper.selectOne(Wrappers.<ResidentAddress>lambdaQuery()
                .eq(ResidentAddress::getId, dto.getAddressId())
                .eq(ResidentAddress::getUserId, userId));
        if (address == null) {
            throw new BizException(ErrorCode.PARAM_ERROR, BizMessages.ADDRESS_REQUIRED);
        }

        // 4. 技能 ID 必须真实存在，防止前端乱传
        List<Skill> skills = skillMapper.selectBatchIds(dto.getSkillIds());
        if (skills.size() != dto.getSkillIds().size()) {
            throw new BizException(ErrorCode.PARAM_ERROR, BizMessages.SKILL_INVALID);
        }

        // 5. 组装需求实体。经纬度从地址冗余一份，后面算距离就不用再查地址表
        Demand demand = new Demand();
        demand.setResidentId(userId);
        demand.setTitle(dto.getTitle());
        demand.setDescription(dto.getDescription());
        demand.setAddressId(address.getId());
        demand.setLng(address.getLng());
        demand.setLat(address.getLat());
        demand.setServiceStart(dto.getServiceStart());
        demand.setServiceEnd(dto.getServiceEnd());
        demand.setDurationHours(calcDurationHours(dto.getServiceStart(), dto.getServiceEnd()));
        demand.setBudget(dto.getBudget());
        demand.setStatus(0);
        // 接单截止 = 服务开始时间：到点还没人接就算过期
        demand.setExpireTime(dto.getServiceStart());

        // 6. 单号里要带自增 ID，但 ID 要插库之后才有，所以先放一个临时值占位
        demand.setDemandNo("TMP" + System.nanoTime());
        demandMapper.insert(demand);

        // 7. 拿到 ID 后生成正式单号，如 XQ202612050001
        String demandNo = "XQ" + LocalDate.now().format(DAY) + String.format("%04d", demand.getId());
        demand.setDemandNo(demandNo);
        demandMapper.updateById(demand);

        // 8. 一条需求对应多条技能，逐条插入关联表
        for (Long skillId : dto.getSkillIds()) {
            DemandSkill ds = new DemandSkill();
            ds.setDemandId(demand.getId());
            ds.setSkillId(skillId);
            demandSkillMapper.insert(ds);
        }

        DemandCreateVo vo = new DemandCreateVo();
        vo.setDemandNo(demandNo);
        vo.setDemandId(demand.getId());
        vo.setStatus(demand.getStatus());
        vo.setDurationHours(demand.getDurationHours());
        return vo;
    }

    /** ---------------- 我的需求列表 ---------------- */
    @Override
    public PageResult<DemandVo> pageMine(DemandQueryDto query) {
        Long userId = UserContext.userId();

        int pageNum = safePageNum(query.getPageNum());
        int pageSize = safePageSize(query.getPageSize());

        // 1. 只查自己的需求，按 ID 倒序（新的在前）；status 传了才加这个条件
        Page<Demand> page = demandMapper.selectPage(new Page<>(pageNum, pageSize),
                Wrappers.<Demand>lambdaQuery()
                        .eq(Demand::getResidentId, userId)
                        .eq(query.getStatus() != null, Demand::getStatus, query.getStatus())
                        .orderByDesc(Demand::getId));

        List<Demand> records = page.getRecords();
        if (records.isEmpty()) {
            return PageResult.of(List.of(), page.getTotal(), pageNum, pageSize);
        }

        // 2. 一次性把这页需求需要的"技能名、地址文字"都查出来，避免循环里查库（N+1）
        List<Long> demandIds = records.stream().map(Demand::getId).toList();
        Map<Long, List<Long>> skillIdsByDemand = groupSkillIds(demandIds);
        Map<Long, String> skillNameMap = skillNameMap(allSkillIds(skillIdsByDemand));

        List<Long> addressIds = records.stream().map(Demand::getAddressId).distinct().toList();
        Map<Long, ResidentAddress> addressMap = addressMapper.selectBatchIds(addressIds).stream()
                .collect(Collectors.toMap(ResidentAddress::getId, a -> a, (a, b) -> a));

        // 3. 内存里拼 VO
        List<DemandVo> list = new ArrayList<>();
        for (Demand d : records) {
            DemandVo vo = new DemandVo();
            vo.setDemandId(d.getId());
            vo.setDemandNo(d.getDemandNo());
            vo.setTitle(d.getTitle());
            vo.setDescription(d.getDescription());
            vo.setServiceStart(d.getServiceStart());
            vo.setServiceEnd(d.getServiceEnd());
            vo.setDurationHours(d.getDurationHours());
            vo.setBudget(d.getBudget());
            vo.setStatus(d.getStatus());
            vo.setStatusText(DEMAND_STATUS_TEXT.getOrDefault(d.getStatus(), ""));
            vo.setCreatedAt(d.getCreatedAt());

            List<Long> ids = skillIdsByDemand.getOrDefault(d.getId(), List.of());
            vo.setSkillIds(ids);
            vo.setSkillNames(ids.stream().map(skillNameMap::get).filter(n -> n != null).toList());

            ResidentAddress addr = addressMap.get(d.getAddressId());
            if (addr != null) {
                vo.setAddressText(addr.getRegion() + " " + addr.getDetail());
            }
            list.add(vo);
        }
        return PageResult.of(list, page.getTotal(), pageNum, pageSize);
    }

    /** ---------------- 接单大厅 ---------------- */
    @Override
    public PageResult<HallDemandVo> pageHall(HallQueryDto query) {
        Long userId = UserContext.userId();

        // 1. 先确认当前用户是审核通过的钟点工，否则不给看大厅
        WorkerProfile worker = findWorkerByUserId(userId);
        if (worker == null) {
            throw new BizException(ErrorCode.QUALIFICATION_INVALID, BizMessages.WORKER_PROFILE_MISSING);
        }
        if (!Integer.valueOf(1).equals(worker.getAuditStatus())) {
            throw new BizException(ErrorCode.QUALIFICATION_INVALID, BizMessages.WORKER_NOT_APPROVED);
        }

        int pageNum = safePageNum(query.getPageNum());
        int pageSize = safePageSize(query.getPageSize());

        // 2. 取出所有"待接单且未过期"的需求
        List<Demand> demands = demandMapper.selectList(Wrappers.<Demand>lambdaQuery()
                .eq(Demand::getStatus, 0)
                .gt(Demand::getExpireTime, LocalDateTime.now())
                .orderByDesc(Demand::getId));
        if (demands.isEmpty()) {
            return PageResult.of(List.of(), 0, pageNum, pageSize);
        }

        // 3. 批量取技能名，按 skillCode 筛选时要用
        List<Long> demandIds = demands.stream().map(Demand::getId).toList();
        Map<Long, List<Long>> skillIdsByDemand = groupSkillIds(demandIds);
        Map<Long, Skill> allSkills = skillMapper.selectList(null).stream()
                .collect(Collectors.toMap(Skill::getId, s -> s, (a, b) -> a));

        // 4. 逐条算距离，超过服务半径的直接丢掉
        int radius = worker.getServiceRadius() == null
                ? properties.getWorker().getDefaultRadius() : worker.getServiceRadius();
        // 前端如果额外传了"最多多少米"，就取两者中更小的那个
        if (query.getMaxDistance() != null) {
            radius = Math.min(radius, query.getMaxDistance());
        }
        List<HallDemandVo> rows = new ArrayList<>();
        for (Demand d : demands) {
            int distance = (int) Math.round(haversine(
                    worker.getServiceLng(), worker.getServiceLat(), d.getLng(), d.getLat()));
            if (distance > radius) {
                continue;
            }
            List<Long> ids = skillIdsByDemand.getOrDefault(d.getId(), List.of());

            // skillCode 传了才筛：需求里必须包含这个服务项目
            if (query.getSkillCode() != null && !query.getSkillCode().isBlank()) {
                boolean hit = ids.stream()
                        .map(allSkills::get)
                        .anyMatch(s -> s != null && query.getSkillCode().equals(s.getCode()));
                if (!hit) {
                    continue;
                }
            }

            HallDemandVo vo = new HallDemandVo();
            vo.setDemandId(d.getId());
            vo.setDemandNo(d.getDemandNo());
            vo.setTitle(d.getTitle());
            vo.setSkillNames(ids.stream().map(allSkills::get).filter(s -> s != null)
                    .map(Skill::getName).toList());
            vo.setServiceStart(d.getServiceStart());
            vo.setServiceEnd(d.getServiceEnd());
            vo.setDurationHours(d.getDurationHours());
            vo.setBudget(d.getBudget());
            vo.setDistance(distance);
            rows.add(vo);
        }

        // 5. 近的排前面
        rows.sort(Comparator.comparingInt(HallDemandVo::getDistance));

        // 6. 过滤发生在内存里，所以分页也在这里手工切一段
        int from = Math.min((pageNum - 1) * pageSize, rows.size());
        int to = Math.min(from + pageSize, rows.size());
        return PageResult.of(new ArrayList<>(rows.subList(from, to)), rows.size(), pageNum, pageSize);
    }

    /** ---------------- 候选推荐 ---------------- */
    @Override
    public CandidateListVo candidates(Long demandId, Boolean refresh) {
        Long userId = UserContext.userId();

        // 1. 需求必须存在，而且是自己的（否则能看到别人需求的候选人）
        Demand demand = demandMapper.selectById(demandId);
        if (demand == null || !userId.equals(demand.getResidentId())) {
            throw new BizException(ErrorCode.PARAM_ERROR, BizMessages.DEMAND_NOT_FOUND);
        }

        CandidateListVo result = new CandidateListVo();
        result.setDemandId(demand.getId());
        result.setDemandNo(demand.getDemandNo());
        result.setTitle(demand.getTitle());
        result.setServiceStart(demand.getServiceStart());
        result.setServiceEnd(demand.getServiceEnd());

        List<Long> demandSkillIds = demandSkillMapper.selectList(Wrappers.<DemandSkill>lambdaQuery()
                        .eq(DemandSkill::getDemandId, demandId))
                .stream().map(DemandSkill::getSkillId).toList();

        // 2. 候选池：审核通过 + 健康证未过期 + 技能全覆盖 + 在服务半径内 + 时段能覆盖 + 没有撞单
        List<WorkerProfile> workers = workerProfileMapper.selectList(Wrappers.<WorkerProfile>lambdaQuery()
                .eq(WorkerProfile::getAuditStatus, 1));
        if (workers.isEmpty()) {
            result.setList(List.of());
            result.setFilterReason("暂无审核通过的钟点工");
            return result;
        }

        List<Long> workerIds = workers.stream().map(WorkerProfile::getId).toList();

        // 每个钟点工会哪些技能
        List<WorkerSkill> allWorkerSkills = workerSkillMapper.selectList(Wrappers.<WorkerSkill>lambdaQuery()
                .in(WorkerSkill::getWorkerId, workerIds));
        Map<Long, List<Long>> skillIdsByWorker = new HashMap<>();
        for (WorkerSkill ws : allWorkerSkills) {
            skillIdsByWorker.computeIfAbsent(ws.getWorkerId(), k -> new ArrayList<>()).add(ws.getSkillId());
        }

        // 每个钟点工的排班
        List<WorkerSchedule> allSchedules = workerScheduleMapper.selectList(Wrappers.<WorkerSchedule>lambdaQuery()
                .in(WorkerSchedule::getWorkerId, workerIds)
                .eq(WorkerSchedule::getStatus, 1));
        Map<Long, List<WorkerSchedule>> scheduleByWorker = allSchedules.stream()
                .collect(Collectors.groupingBy(WorkerSchedule::getWorkerId));

        // 已经占用的订单（待服务 2 / 服务中 3），用来判断时间是否撞车
        List<ServiceOrder> busyOrders = orderMapper.selectList(Wrappers.<ServiceOrder>lambdaQuery()
                .in(ServiceOrder::getWorkerId, workerIds)
                .in(ServiceOrder::getOrderStatus, 2, 3));

        // 主技能单价：取需求里 ID 最小的那个技能，用它估报价
        Long primarySkillId = demandSkillIds.stream().min(Long::compareTo).orElse(null);
        Skill primarySkill = primarySkillId == null ? null : skillMapper.selectById(primarySkillId);
        BigDecimal basePrice = primarySkill == null || primarySkill.getBasePrice() == null
                ? new BigDecimal("50") : primarySkill.getBasePrice();

        // 客户昵称
        Map<Long, SysUser> userMap = sysUserMapper.selectBatchIds(
                        workers.stream().map(WorkerProfile::getUserId).toList()).stream()
                .collect(Collectors.toMap(SysUser::getId, u -> u, (a, b) -> a));

        // 3. 硬过滤
        List<CandidateVo> list = new ArrayList<>();
        for (WorkerProfile w : workers) {
            // 3.1 健康证：没有或者已过期都不行
            if (w.getHealthCertExpire() == null
                    || w.getHealthCertExpire().isBefore(demand.getServiceStart().toLocalDate())) {
                continue;
            }
            // 3.2 技能：需求的每一项都必须会
            List<Long> workerSkillIds = skillIdsByWorker.getOrDefault(w.getId(), List.of());
            if (!workerSkillIds.containsAll(demandSkillIds)) {
                continue;
            }
            // 3.3 距离：不能超过钟点工设置的最大半径
            int distance = (int) Math.round(haversine(w.getServiceLng(), w.getServiceLat(),
                    demand.getLng(), demand.getLat()));
            int radius = w.getServiceRadius() == null
                    ? properties.getWorker().getDefaultRadius() : w.getServiceRadius();
            if (distance > radius) {
                continue;
            }
            // 3.4 时段：当天排班要能完整覆盖需求时段
            if (!scheduleCovers(scheduleByWorker.get(w.getId()), demand)) {
                continue;
            }
            // 3.5 撞单：同一时间段已经有别的订单在做，就不能再接
            if (hasTimeConflict(busyOrders, w.getId(), demand)) {
                continue;
            }

            // 4. 打分：四个分项各自 0—100，再按 40/25/20/15 加权
            BigDecimal scoreReview = percent(w.getRatingAvg(), 5);
            BigDecimal scoreFinish = w.getAcceptRate() == null ? new BigDecimal("100") : w.getAcceptRate();
            BigDecimal scoreResponse = scoreResponse(w.getAvgResponseSec());
            BigDecimal scorePrice = scorePrice(basePrice, demand);

            BigDecimal total = scoreReview.multiply(BigDecimal.valueOf(properties.getMatch().getWeightReview()))
                    .add(scoreFinish.multiply(BigDecimal.valueOf(properties.getMatch().getWeightFinish())))
                    .add(scoreResponse.multiply(BigDecimal.valueOf(properties.getMatch().getWeightResponse())))
                    .add(scorePrice.multiply(BigDecimal.valueOf(properties.getMatch().getWeightPrice())))
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

            CandidateVo vo = new CandidateVo();
            vo.setWorkerId(w.getId());
            SysUser u = userMap.get(w.getUserId());
            if (u != null) {
                vo.setNickname(u.getNickname());
                vo.setAvatar(u.getAvatar());
            }
            vo.setDistance(distance);
            vo.setScoreReview(scoreReview);
            vo.setScoreFinish(scoreFinish);
            vo.setScoreResponse(scoreResponse);
            vo.setScorePrice(scorePrice);
            vo.setTotalScore(total);
            list.add(vo);
        }

        // 5. 总分高的排前面，取前 N 名，补上名次
        list.sort(Comparator.comparing(CandidateVo::getTotalScore).reversed());
        int topN = properties.getMatch().getTopN();
        if (list.size() > topN) {
            list = new ArrayList<>(list.subList(0, topN));
        }
        for (int i = 0; i < list.size(); i++) {
            list.get(i).setRankNo(i + 1);
        }

        result.setList(list);
        result.setFilterReason(list.isEmpty()
                ? "当前无满足“技能全覆盖 + 服务半径 + 可服务时段 + 资质有效”的钟点工" : "");
        return result;
    }

    // ================== 下面是私有工具方法 ==================

    /** 服务时长（小时），不足 1 小时按 1 小时算，保留 1 位小数 */
    private BigDecimal calcDurationHours(LocalDateTime start, LocalDateTime end) {
        long minutes = Duration.between(start, end).toMinutes();
        BigDecimal hours = BigDecimal.valueOf(minutes)
                .divide(BigDecimal.valueOf(60), 1, RoundingMode.HALF_UP);
        return hours.compareTo(BigDecimal.ONE) < 0 ? BigDecimal.ONE : hours;
    }

    /** 把一页需求的技能 ID 按需求分组 */
    private Map<Long, List<Long>> groupSkillIds(List<Long> demandIds) {
        List<DemandSkill> rows = demandSkillMapper.selectList(Wrappers.<DemandSkill>lambdaQuery()
                .in(DemandSkill::getDemandId, demandIds));
        Map<Long, List<Long>> map = new HashMap<>();
        for (DemandSkill ds : rows) {
            map.computeIfAbsent(ds.getDemandId(), k -> new ArrayList<>()).add(ds.getSkillId());
        }
        return map;
    }

    private List<Long> allSkillIds(Map<Long, List<Long>> grouped) {
        return grouped.values().stream().flatMap(List::stream).distinct().toList();
    }

    /** 技能 ID → 名称 */
    private Map<Long, String> skillNameMap(List<Long> skillIds) {
        if (skillIds.isEmpty()) {
            return Map.of();
        }
        return skillMapper.selectBatchIds(skillIds).stream()
                .collect(Collectors.toMap(Skill::getId, Skill::getName, (a, b) -> a));
    }

    /** 根据登录用户找钟点工档案（一个用户最多一份档案） */
    private WorkerProfile findWorkerByUserId(Long userId) {
        return workerProfileMapper.selectOne(Wrappers.<WorkerProfile>lambdaQuery()
                .eq(WorkerProfile::getUserId, userId)
                .last("limit 1"));
    }

    /** 当天的排班能不能完整覆盖需求的开始和结束时间 */
    private boolean scheduleCovers(List<WorkerSchedule> schedules, Demand demand) {
        if (schedules == null || schedules.isEmpty()) {
            return false;
        }
        // 周一=1 … 周日=7，和数据库的约定一致
        int weekday = demand.getServiceStart().getDayOfWeek().getValue();
        LocalTime start = demand.getServiceStart().toLocalTime();
        LocalTime end = demand.getServiceEnd().toLocalTime();
        for (WorkerSchedule s : schedules) {
            if (!Integer.valueOf(weekday).equals(s.getWeekday())) {
                continue;
            }
            if (!start.isBefore(s.getStartTime()) && !end.isAfter(s.getEndTime())) {
                return true;
            }
        }
        return false;
    }

    /** 同一钟点工在需求时段内是否已经有别的订单 */
    private boolean hasTimeConflict(List<ServiceOrder> orders, Long workerId, Demand demand) {
        for (ServiceOrder o : orders) {
            if (!workerId.equals(o.getWorkerId())) {
                continue;
            }
            // 两个时间段重叠的判定：A 开始 < B 结束 且 A 结束 > B 开始
            boolean overlap = o.getServiceStart().isBefore(demand.getServiceEnd())
                    && o.getServiceEnd().isAfter(demand.getServiceStart());
            if (overlap) {
                return true;
            }
        }
        return false;
    }

    /** 星级换算成百分制：4.8 星 → 96 分 */
    private BigDecimal percent(BigDecimal value, int max) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        return value.multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(max), 2, RoundingMode.HALF_UP);
    }

    /** 响应速度分：60 秒以内满分，之后每慢 6 秒扣 1 分，最低 0 分 */
    private BigDecimal scoreResponse(Integer avgResponseSec) {
        int sec = avgResponseSec == null ? 60 : avgResponseSec;
        double score = 100 - (Math.max(0, sec - 60) / 6.0);
        score = Math.max(0, Math.min(100, score));
        return BigDecimal.valueOf(score).setScale(2, RoundingMode.HALF_UP);
    }

    /** 价格匹配分：没填预算按 88 分；填了就算报价和预算的差距，最低 40 分 */
    private BigDecimal scorePrice(BigDecimal basePrice, Demand demand) {
        if (demand.getBudget() == null || demand.getBudget().compareTo(BigDecimal.ZERO) <= 0) {
            return new BigDecimal("88.00");
        }
        BigDecimal quote = basePrice.multiply(demand.getDurationHours());
        BigDecimal diff = quote.subtract(demand.getBudget()).abs()
                .divide(demand.getBudget(), 4, RoundingMode.HALF_UP);
        BigDecimal score = BigDecimal.valueOf(100).subtract(diff.multiply(BigDecimal.valueOf(100)));
        if (score.compareTo(BigDecimal.valueOf(40)) < 0) {
            score = BigDecimal.valueOf(40);
        }
        return score.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 两点间球面距离（米），也就是常说的 Haversine 公式。
     * 不用地图 SDK，纯算数，够本系统用。
     */
    static double haversine(BigDecimal lng1, BigDecimal lat1, BigDecimal lng2, BigDecimal lat2) {
        if (lng1 == null || lat1 == null || lng2 == null || lat2 == null) {
            return Double.MAX_VALUE;
        }
        double earthRadius = 6371000;
        double radLat1 = Math.toRadians(lat1.doubleValue());
        double radLat2 = Math.toRadians(lat2.doubleValue());
        double deltaLat = radLat2 - radLat1;
        double deltaLng = Math.toRadians(lng2.doubleValue() - lng1.doubleValue());
        double a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2)
                + Math.cos(radLat1) * Math.cos(radLat2) * Math.sin(deltaLng / 2) * Math.sin(deltaLng / 2);
        return earthRadius * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    private int safePageNum(Integer pageNum) {
        return Math.max(pageNum == null ? 1 : pageNum, 1);
    }

    private int safePageSize(Integer pageSize) {
        int size = pageSize == null ? 10 : pageSize;
        return Math.min(Math.max(size, 1), 100);
    }
}
