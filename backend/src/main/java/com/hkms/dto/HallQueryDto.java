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
 * 接单大厅查询入参（入参）
 */
@Data
@Schema(description = "接单大厅查询入参")
public class HallQueryDto extends PageQuery {

    /** 服务项目编码，可选 */
    private String skillCode;

    /** 最大距离（米），可选 */
    @Min(0)
    private Integer maxDistance;
}

