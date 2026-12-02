package com.hkms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 资质审核列表查询入参（入参）
 */
@Data
@Schema(description = "资质审核列表查询入参")
public class AuditQueryDto extends PageQuery {

    /** 审核状态：0 待审 1 通过 2 驳回 */
    @Min(0)
    @Max(2)
    private Integer auditStatus;
}

