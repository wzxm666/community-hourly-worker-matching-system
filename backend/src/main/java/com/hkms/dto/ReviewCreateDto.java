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
import java.util.List;
import lombok.Data;

/**
 * 提交评价入参（入参）
 */
@Data
@Schema(description = "提交评价入参")
public class ReviewCreateDto {

    /** 订单 ID */
    @NotNull(message = "订单 ID 不能为空")
    private Long orderId;

    /** 星级 1-5 */
    @NotNull(message = "请评分")
    @Min(1)
    @Max(5)
    private Integer score;

    /** 评价内容 */
    @Size(max = 300, message = "评价内容最长 300 个字符")
    private String content;

    /** 标签，如 准时/细致 */
    private List<String> tags;

    /** 是否匿名：1 是 0 否 */
    @Min(0)
    @Max(1)
    private Integer isAnonymous;
}

