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
 * 订单列表查询入参（入参）
 */
@Data
@Schema(description = "订单列表查询入参")
public class OrderQueryDto extends PageQuery {

    /** 订单状态，空为全部 */
    @Min(0)
    @Max(6)
    private Integer orderStatus;
}

