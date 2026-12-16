package com.hkms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 钟点工接单入参
 */
@Data
@Schema(description = "钟点工接单入参")
public class OrderAcceptDto {

    /** 要接的需求 ID */
    @NotNull(message = "需求 ID 不能为空")
    private Long demandId;
}
