package com.hkms.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import lombok.Data;

/**
 * 钟点工排行榜条目（出参）
 */
@Data
@Schema(description = "钟点工排行榜条目")
public class WorkerRankVo {

    /** 名次，从 1 开始 */
    private Integer rank;

    /** 钟点工档案 ID */
    private Long workerId;

    /** 昵称 */
    private String nickname;

    /** 头像 */
    private String avatar;

    /** 平均星级 */
    private BigDecimal ratingAvg;

    /** 完成订单数 */
    private Integer orderCount;

    /** 综合得分 = 平均星级 × 20 + 完成订单数 */
    private Double score;
}