package com.hkms.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import lombok.Data;

/**
 * 候选钟点工（出参）
 */
@Data
@Schema(description = "候选钟点工")
public class CandidateVo {

    /** 钟点工档案 ID */
    private Long workerId;

    /** 昵称 */
    private String nickname;

    /** 头像 */
    private String avatar;

    /** 距离（米） */
    private Integer distance;

    /** 评价维度得分 */
    private BigDecimal scoreReview;

    /** 完成率维度得分 */
    private BigDecimal scoreFinish;

    /** 响应速度得分 */
    private BigDecimal scoreResponse;

    /** 价格匹配度得分 */
    private BigDecimal scorePrice;

    /** 加权总分 */
    private BigDecimal totalScore;

    /** 排名，从 1 开始 */
    private Integer rankNo;
}

