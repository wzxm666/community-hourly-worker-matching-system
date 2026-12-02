package com.hkms.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import lombok.Data;

/**
 * 资质审核列表项（出参）
 */
@Data
@Schema(description = "资质审核列表项")
public class AuditItemVo {

    /** 档案 ID */
    private Long workerId;

    /** 真实姓名 */
    private String realName;

    /** 昵称 */
    private String nickname;

    /** 身份证号（脱敏） */
    private String idCardNo;

    /** 健康证号 */
    private String healthCertNo;

    /** 有效期 */
    private LocalDate healthCertExpire;

    /** 距到期天数 */
    private Integer expireDays;

    /** 从业年限 */
    private Integer workYears;

    /** 0 待审 1 通过 2 驳回 */
    private Integer auditStatus;

    /** 审核意见 */
    private String auditRemark;
}

