package com.hkms.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

/**
 * 接单大厅需求（出参）
 */
@Data
@Schema(description = "接单大厅需求")
public class HallDemandVo {

    /** 需求 ID */
    private Long demandId;

    /** 需求单号 */
    private String demandNo;

    /** 标题 */
    private String title;

    /** 服务项目 */
    private List<String> skillNames;

    /** 开始时间 */
    private LocalDateTime serviceStart;

    /** 结束时间 */
    private LocalDateTime serviceEnd;

    /** 时长（小时） */
    private BigDecimal durationHours;

    /** 预算 */
    private BigDecimal budget;

    /** 距离（米） */
    private Integer distance;
}

