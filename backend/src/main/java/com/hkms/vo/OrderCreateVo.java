package com.hkms.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import lombok.Data;

/**
 * 创建订单结果（出参）
 */
@Data
@Schema(description = "创建订单结果")
public class OrderCreateVo {

    /** 订单号，DD + yyyyMMdd + 4 位流水 */
    private String orderNo;

    /** 订单主键 */
    private Long orderId;

    /** 订单金额 */
    private BigDecimal amount;

    /** 平台抽成（模拟） */
    private BigDecimal platformFee;

    /** 钟点工实得（模拟） */
    private BigDecimal workerIncome;

    /** 固定 1 待支付 */
    private Integer orderStatus;
}

