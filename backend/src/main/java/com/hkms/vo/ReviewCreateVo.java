package com.hkms.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import lombok.Data;

/**
 * 提交评价结果（出参）
 */
@Data
@Schema(description = "提交评价结果")
public class ReviewCreateVo {

    /** 评价主键 */
    private Long reviewId;

    /** 回写后的平均星级 */
    private BigDecimal ratingAvg;

    /** 回写后的评价条数 */
    private Integer ratingCount;
}

