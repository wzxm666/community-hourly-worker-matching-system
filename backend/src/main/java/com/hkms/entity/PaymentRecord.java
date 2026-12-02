package com.hkms.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 模拟支付流水
 */
@Data
@TableName("payment_record")
public class PaymentRecord {

    /** 主键 */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 支付流水号，如 PAY202611230001 */
    private String payNo;

    /** 订单 ID */
    private Long orderId;

    /** 付款人用户 ID */
    private Long payerId;

    /** 支付金额 */
    private BigDecimal amount;

    /** 1 微信模拟 2 支付宝模拟 3 余额模拟 */
    private Integer channel;

    /** 0 待支付 1 成功 2 失败 3 已退款 */
    private Integer status;

    /** 模拟第三方交易号 */
    private String mockTradeNo;

    /** 支付时间 */
    private LocalDateTime payTime;

    /** 退款时间 */
    private LocalDateTime refundTime;

    /** 备注，界面提示“模拟支付” */
    private String remark;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}

