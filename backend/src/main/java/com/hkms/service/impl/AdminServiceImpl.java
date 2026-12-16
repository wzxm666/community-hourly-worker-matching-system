package com.hkms.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hkms.common.BizException;
import com.hkms.common.BizMessages;
import com.hkms.common.ErrorCode;
import com.hkms.common.PageResult;
import com.hkms.common.UserContext;
import com.hkms.dto.AuditQueryDto;
import com.hkms.dto.WorkerAuditDto;
import com.hkms.entity.SysUser;
import com.hkms.entity.WorkerProfile;
import com.hkms.mapper.SysUserMapper;
import com.hkms.mapper.WorkerProfileMapper;
import com.hkms.service.AdminService;
import com.hkms.vo.AuditItemVo;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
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
 * 管理端业务实现（资质审核）
 * <p>
 * 审核只有两个结果：1 通过、2 驳回。驳回必须写原因，方便钟点工知道哪里要改。
 * 审核通过后，这个钟点工才会出现在居民的候选推荐里（推荐里会再查 audit_status = 1）。
 */
@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final WorkerProfileMapper workerProfileMapper;
    private final SysUserMapper sysUserMapper;

    /** M01 审核列表：按审核状态筛选，待审核的排前面 */
    @Override
    public PageResult<AuditItemVo> auditPage(AuditQueryDto query) {
        int pageNum = Math.max(query.getPageNum() == null ? 1 : query.getPageNum(), 1);
        int pageSize = Math.min(Math.max(query.getPageSize() == null ? 10 : query.getPageSize(), 1), 100);

        Page<WorkerProfile> page = workerProfileMapper.selectPage(new Page<>(pageNum, pageSize),
                Wrappers.<WorkerProfile>lambdaQuery()
                        .eq(query.getAuditStatus() != null, WorkerProfile::getAuditStatus, query.getAuditStatus())
                        .orderByAsc(WorkerProfile::getAuditStatus)
                        .orderByDesc(WorkerProfile::getId));

        List<WorkerProfile> records = page.getRecords();
        if (records.isEmpty()) {
            return PageResult.of(List.of(), page.getTotal(), pageNum, pageSize);
        }

        // 一次性拿出这些档案对应的账号昵称
        Map<Long, SysUser> userMap = sysUserMapper.selectBatchIds(
                        records.stream().map(WorkerProfile::getUserId).toList()).stream()
                .collect(Collectors.toMap(SysUser::getId, u -> u, (a, b) -> a));

        List<AuditItemVo> list = new ArrayList<>();
        for (WorkerProfile p : records) {
            AuditItemVo vo = new AuditItemVo();
            // 同名字段一次拷完：realName / healthCertNo / healthCertExpire / workYears /
            // intro / auditStatus / auditRemark
            BeanUtils.copyProperties(p, vo);

            vo.setWorkerId(p.getId());                          // 实体叫 id，VO 叫 workerId
            vo.setIdCardNo(maskIdCard(p.getIdCardNo()));         // 列表里脱敏，避免身份证号到处显示
            vo.setDaysToExpire(daysToExpire(p.getHealthCertExpire())); // 算出来的，不是照抄

            SysUser user = userMap.get(p.getUserId());
            if (user != null) {
                vo.setNickname(user.getNickname());
            }
            list.add(vo);
        }
        return PageResult.of(list, page.getTotal(), pageNum, pageSize);
    }

    /** M02 审核：通过或驳回 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> audit(Long workerId, WorkerAuditDto dto) {
        WorkerProfile profile = workerProfileMapper.selectById(workerId);
        if (profile == null) {
            throw new BizException(ErrorCode.PARAM_ERROR, BizMessages.WORKER_PROFILE_NOT_FOUND);
        }
        // 驳回（2）必须写原因
        if (Integer.valueOf(2).equals(dto.getAuditStatus())
                && (dto.getAuditRemark() == null || dto.getAuditRemark().isBlank())) {
            throw new BizException(ErrorCode.PARAM_ERROR, BizMessages.AUDIT_REMARK_REQUIRED);
        }

        LocalDateTime now = LocalDateTime.now();
        WorkerProfile update = new WorkerProfile();
        update.setId(workerId);
        update.setAuditStatus(dto.getAuditStatus());
        update.setAuditRemark(dto.getAuditRemark());
        update.setAuditTime(now);
        update.setAuditAdminId(UserContext.userId());
        workerProfileMapper.updateById(update);

        Map<String, Object> result = new HashMap<>();
        result.put("workerId", workerId);
        result.put("auditStatus", dto.getAuditStatus());
        result.put("auditRemark", dto.getAuditRemark());
        result.put("auditTime", now);
        return result;
    }

    // ================== 私有工具方法 ==================

    /** 身份证脱敏：保留前 6 位和后 4 位，中间打星号 */
    private String maskIdCard(String idCardNo) {
        if (idCardNo == null || idCardNo.length() < 10) {
            return idCardNo;
        }
        return idCardNo.substring(0, 6)
                + "*".repeat(idCardNo.length() - 10)
                + idCardNo.substring(idCardNo.length() - 4);
    }

    /** 距健康证到期还有多少天，没填返回 null */
    private Integer daysToExpire(LocalDate expire) {
        return expire == null ? null : (int) ChronoUnit.DAYS.between(LocalDate.now(), expire);
    }
}
