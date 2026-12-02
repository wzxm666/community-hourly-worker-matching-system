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
 * 邀请下单入参（入参）
 */
@Data
@Schema(description = "邀请下单入参")
public class OrderCreateDto {

    /** 需求 ID */
    @NotNull(message = "需求 ID 不能为空")
    private Long demandId;

    /** 钟点工档案 ID */
    @NotNull(message = "请选择钟点工")
    private Long workerId;

    /** 备注 */
    @Size(max = 200, message = "备注最长 200 个字符")
    private String remark;
}

