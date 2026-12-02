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
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

/**
 * 发布需求入参（入参）
 */
@Data
@Schema(description = "发布需求入参")
public class DemandCreateDto {

    /** 需求标题 */
    @NotBlank(message = "需求标题不能为空")
    @Size(max = 100, message = "需求标题最长 100 个字符")
    private String title;

    /** 服务项目 ID，可多选，1-5 项 */
    @NotEmpty(message = "请至少选择一个服务项目")
    @Size(max = 5, message = "服务项目最多选择 5 项")
    private List<Long> skillIds;

    /** 服务地址 ID（须属于当前居民） */
    @NotNull(message = "请选择服务地址")
    private Long addressId;

    /** 期望服务开始时间 */
    @NotNull(message = "请选择服务开始时间")
    private LocalDateTime serviceStart;

    /** 期望服务结束时间 */
    @NotNull(message = "请选择服务结束时间")
    private LocalDateTime serviceEnd;

    /** 预算（元），可为空 */
    @DecimalMin(value = "0", message = "预算不能为负")
    private BigDecimal budget;

    /** 补充说明 */
    @Size(max = 500, message = "补充说明最长 500 个字符")
    private String description;
}

