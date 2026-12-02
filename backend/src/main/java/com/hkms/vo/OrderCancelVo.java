package com.hkms.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 取消订单结果（出参）
 */
@Data
@Schema(description = "取消订单结果")
public class OrderCancelVo {

    /** 5 已取消；已支付则为 6 退款中 */
    private Integer orderStatus;

    /** 1 居民 2 钟点工 3 管理员 */
    private Integer cancelBy;

    /** 取消原因 */
    private String cancelReason;
}

