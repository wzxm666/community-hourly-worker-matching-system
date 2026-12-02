package com.hkms.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 订单（出参）
 */
@Data
@Schema(description = "订单")
public class OrderVo {

    /** 订单 ID */
    private Long orderId;

    /** 订单号 */
    private String orderNo;

    /** 来源需求 ID */
    private Long demandId;

    /** 服务项目名称 */
    private String skillName;

    /** 钟点工档案 ID */
    private Long workerId;

    /** 钟点工昵称 */
    private String workerNickname;

    /** 居民昵称 */
    private String residentNickname;

    /** 服务开始 */
    private LocalDateTime serviceStart;

    /** 服务结束 */
    private LocalDateTime serviceEnd;

    /** 订单金额 */
    private BigDecimal amount;

    /** 平台抽成（模拟） */
    private BigDecimal platformFee;

    /** 钟点工实得（模拟） */
    private BigDecimal workerIncome;

    /** 0 未支付 1 已支付 2 已退款 */
    private Integer payStatus;

    /** 1 待支付 2 待服务 3 服务中 4 已完成 5 已取消 6 退款中 */
    private Integer orderStatus;

    /** 状态中文 */
    private String statusText;

    /** 下单时间 */
    private LocalDateTime createdAt;
}

