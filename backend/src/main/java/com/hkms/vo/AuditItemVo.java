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

    /** 距到期天数（前端按这个值给"即将到期"的标签上色，负数表示已过期） */
    private Integer daysToExpire;

    /** 从业年限 */
    private Integer workYears;

    /** 个人简介 */
    private String intro;

    /** 0 待审 1 通过 2 驳回 */
    private Integer auditStatus;

    /** 审核意见 */
    private String auditRemark;
}

