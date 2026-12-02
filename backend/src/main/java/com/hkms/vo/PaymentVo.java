package com.hkms.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 模拟支付结果（出参）
 */
@Data
@Schema(description = "模拟支付结果")
public class PaymentVo {

    /** 支付流水号 */
    private String payNo;

    /** 1 成功 */
    private Integer payStatus;

    /** 支付后订单状态（2 待服务） */
    private Integer orderStatus;

    /** 模拟第三方交易号 */
    private String mockTradeNo;

    /** 支付金额 */
    private BigDecimal amount;

    /** 1 微信模拟 2 支付宝模拟 3 余额模拟 */
    private Integer channel;

    /** 支付时间 */
    private LocalDateTime payTime;

    /** 备注，固定“模拟支付” */
    private String remark;
}

