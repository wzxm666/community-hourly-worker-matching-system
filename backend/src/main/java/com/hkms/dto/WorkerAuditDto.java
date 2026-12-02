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
 * 资质审核入参（workerId 走路径参数）（入参）
 */
@Data
@Schema(description = "资质审核入参（workerId 走路径参数）")
public class WorkerAuditDto {

    /** 1 通过 2 驳回 */
    @NotNull(message = "请选择审核结果")
    @Min(1)
    @Max(2)
    private Integer auditStatus;

    /** 审核意见，驳回时必填 */
    @Size(max = 200, message = "审核意见最长 200 个字符")
    private String auditRemark;
}

