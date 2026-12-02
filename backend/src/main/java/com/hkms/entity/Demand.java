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
 * 居民服务需求
 */
@Data
@TableName("demand")
public class Demand {

    /** 主键 */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 需求单号，如 XQ202611230001 */
    private String demandNo;

    /** 发布人（居民） */
    private Long residentId;

    /** 需求标题 */
    private String title;

    /** 补充说明 */
    private String description;

    /** 服务地址 */
    private Long addressId;

    /** 服务地点经度（冗余自地址） */
    private BigDecimal lng;

    /** 服务地点纬度 */
    private BigDecimal lat;

    /** 期望服务开始时间 */
    private LocalDateTime serviceStart;

    /** 期望服务结束时间 */
    private LocalDateTime serviceEnd;

    /** 预计时长（小时） */
    private BigDecimal durationHours;

    /** 预算金额 */
    private BigDecimal budget;

    /** 0 待推荐 1 已接单 2 服务中 3 已完成 4 已取消 5 已过期 */
    private Integer status;

    /** 接单截止时间，超时置为已过期 */
    private LocalDateTime expireTime;

    /** 取消原因 */
    private String cancelReason;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}

