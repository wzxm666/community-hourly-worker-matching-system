package com.hkms.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 钟点工档案
 */
@Data
@TableName("worker_profile")
public class WorkerProfile {

    /** 主键 */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 关联 sys_user */
    private Long userId;

    /** 真实姓名（模拟实名填报） */
    private String realName;

    /** 证件号，加密存储，页面脱敏 */
    private String idCardNo;

    /** 证件照片地址 */
    private String idCardUrl;

    /** 健康证号（模拟核验） */
    private String healthCertNo;

    /** 健康证图片地址 */
    private String healthCertUrl;

    /** 健康证有效期，到期提醒依据 */
    private LocalDate healthCertExpire;

    /** 0 待审核 1 通过 2 驳回 */
    private Integer auditStatus;

    /** 审核意见，驳回时必填 */
    private String auditRemark;

    /** 审核时间 */
    private LocalDateTime auditTime;

    /** 审核管理员 ID */
    private Long auditAdminId;

    /** 0 未知 1 男 2 女 */
    private Integer gender;

    /** 出生年份 */
    private Integer birthYear;

    /** 从业年限 */
    private Integer workYears;

    /** 个人简介 */
    private String intro;

    /** 接单中心点经度 */
    private BigDecimal serviceLng;

    /** 接单中心点纬度 */
    private BigDecimal serviceLat;

    /** 接单中心点地址描述 */
    private String address;

    /** 最大服务半径（米） */
    private Integer serviceRadius;

    /** 平均星级，由评价汇总维护 */
    private BigDecimal ratingAvg;

    /** 评价条数 */
    private Integer ratingCount;

    /** 累计接单数 */
    private Integer orderCount;

    /** 订单完成率（%） */
    private BigDecimal acceptRate;

    /** 平均响应秒数 */
    private Integer avgResponseSec;

    /** 模拟收款账户，仅用于结算记录展示 */
    private String mockAccount;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}

