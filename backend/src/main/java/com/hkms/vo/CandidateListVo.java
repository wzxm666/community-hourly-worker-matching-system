package com.hkms.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

/**
 * 候选推荐结果（出参）
 */
@Data
@Schema(description = "候选推荐结果")
public class CandidateListVo {

    /** 需求 ID */
    private Long demandId;

    /** 需求单号 */
    private String demandNo;

    /** 需求标题 */
    private String title;

    /** 期望开始时间 */
    private LocalDateTime serviceStart;

    /** 期望结束时间 */
    private LocalDateTime serviceEnd;

    /** 候选列表，最多 10 条 */
    private List<CandidateVo> list;

    /** 无候选时的原因说明 */
    private String filterReason;
}

