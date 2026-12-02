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
 * 需求列表查询入参（入参）
 */
@Data
@Schema(description = "需求列表查询入参")
public class DemandQueryDto extends PageQuery {

    /** 需求状态，空为全部 */
    @Min(0)
    @Max(5)
    private Integer status;
}

