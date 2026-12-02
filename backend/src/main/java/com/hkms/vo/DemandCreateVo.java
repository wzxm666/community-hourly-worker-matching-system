package com.hkms.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import lombok.Data;

/**
 * 发布需求结果（出参）
 */
@Data
@Schema(description = "发布需求结果")
public class DemandCreateVo {

    /** 需求单号，XQ + yyyyMMdd + 4 位流水 */
    private String demandNo;

    /** 需求主键 */
    private Long demandId;

    /** 状态，固定 0 待推荐 */
    private Integer status;

    /** 按时段计算出的时长（小时） */
    private BigDecimal durationHours;
}

