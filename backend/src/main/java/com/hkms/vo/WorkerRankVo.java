package com.hkms.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import lombok.Data;

/**
 * 钟点工周榜条目（出参）：分数只统计本周数据
 */
@Data
@Schema(description = "钟点工周榜条目")
public class WorkerRankVo {

    /** 名次，从 1 开始 */
    private Integer rank;

    /** 钟点工档案 ID */
    private Long workerId;

    /** 昵称 */
    private String nickname;

    /** 头像 */
    private String avatar;

    /** 本周评价平均分（本周没有评价则为 0） */
    private BigDecimal weekRatingAvg;

    /** 本周完成订单数 */
    private Integer weekOrderCount;

    /** 本周综合得分 = 本周评价平均分 × 20 + 本周完成订单数 */
    private Double score;
}