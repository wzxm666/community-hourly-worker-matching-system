package com.hkms.service;

import com.hkms.common.PageResult;
import com.hkms.dto.AuditQueryDto;
import com.hkms.dto.WorkerAuditDto;
import com.hkms.vo.AuditItemVo;
import java.util.Map;

/**
 * 管理端业务（M 组）——目前只做钟点工资质审核这条主线
 */
public interface AdminService {

    /** M01 资质审核列表分页 */
    PageResult<AuditItemVo> auditPage(AuditQueryDto query);

    /** M02 审核通过 / 驳回 */
    Map<String, Object> audit(Long workerId, WorkerAuditDto dto);
}
