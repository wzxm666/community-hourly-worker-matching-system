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
 * 服务订单
 */
@Data
@TableName("service_order")
public class ServiceOrder {

    /** 主键 */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 订单号，如 DD202611230001 */
    private String orderNo;

    /** 来源需求单，一单一需求 */
    private Long demandId;

    /** 居民用户 ID */
    private Long residentId;

    /** 钟点工档案 ID */
    private Long workerId;

    /** 主服务项目 */
    private Long skillId;

    /** 服务开始时间 */
    private LocalDateTime serviceStart;

    /** 服务结束时间 */
    private LocalDateTime serviceEnd;

    /** 订单金额（元） */
    private BigDecimal amount;

    /** 平台抽成（模拟） */
    private BigDecimal platformFee;

    /** 钟点工实得（模拟） */
    private BigDecimal workerIncome;

    /** 0 未支付 1 已支付 2 已退款 */
    private Integer payStatus;

    /** 1 待支付 2 待服务 3 服务中 4 已完成 5 已取消 6 退款中 */
    private Integer orderStatus;

    /** 1 居民 2 钟点工 3 管理员 */
    private Integer cancelBy;

    /** 取消原因 */
    private String cancelReason;

    /** 接单时间，响应速度统计依据 */
    private LocalDateTime acceptTime;

    /** 服务完成时间 */
    private LocalDateTime finishTime;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}

