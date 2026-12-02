package com.hkms.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

/**
 * 需求单（出参）
 */
@Data
@Schema(description = "需求单")
public class DemandVo {

    /** 需求 ID */
    private Long demandId;

    /** 需求单号 */
    private String demandNo;

    /** 标题 */
    private String title;

    /** 补充说明 */
    private String description;

    /** 服务项目 ID 列表 */
    private List<Long> skillIds;

    /** 服务项目名称列表 */
    private List<String> skillNames;

    /** 服务地址文本 */
    private String addressText;

    /** 期望开始时间 */
    private LocalDateTime serviceStart;

    /** 期望结束时间 */
    private LocalDateTime serviceEnd;

    /** 预计时长（小时） */
    private BigDecimal durationHours;

    /** 预算 */
    private BigDecimal budget;

    /** 状态值 */
    private Integer status;

    /** 状态中文 */
    private String statusText;

    /** 候选数量（我的需求列表用，来自 match_record 计数） */
    private Integer candidateCount;

    /** 创建时间 */
    private LocalDateTime createdAt;
}

