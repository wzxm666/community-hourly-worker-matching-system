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
 * 取消订单入参（入参）
 */
@Data
@Schema(description = "取消订单入参")
public class OrderCancelDto {

    /** 取消原因 */
    @Size(max = 200, message = "取消原因最长 200 个字符")
    private String cancelReason;
}

