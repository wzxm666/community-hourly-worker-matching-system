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
 * 模拟支付入参（入参）
 */
@Data
@Schema(description = "模拟支付入参")
public class PaymentDto {

    /** 订单 ID */
    @NotNull(message = "订单 ID 不能为空")
    private Long orderId;

    /** 渠道：1 微信模拟 2 支付宝模拟 3 余额模拟 */
    @NotNull(message = "请选择支付渠道")
    @Min(1)
    @Max(3)
    private Integer channel;
}

