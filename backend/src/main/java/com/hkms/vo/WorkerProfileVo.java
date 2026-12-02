package com.hkms.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.Data;

/**
 * 钟点工档案（本人/管理员视图）（出参）
 */
@Data
@Schema(description = "钟点工档案（本人/管理员视图）")
public class WorkerProfileVo {

    /** 档案 ID */
    private Long workerId;

    /** 用户 ID */
    private Long userId;

    /** 昵称 */
    private String nickname;

    /** 手机号（脱敏） */
    private String phone;

    /** 真实姓名 */
    private String realName;

    /** 身份证号（脱敏） */
    private String idCardNo;

    /** 证件照片 */
    private String idCardUrl;

    /** 性别 */
    private Integer gender;

    /** 出生年份 */
    private Integer birthYear;

    /** 从业年限 */
    private Integer workYears;

    /** 个人简介 */
    private String intro;

    /** 健康证号（脱敏） */
    private String healthCertNo;

    /** 健康证图片 */
    private String healthCertUrl;

    /** 健康证有效期 */
    private LocalDate healthCertExpire;

    /** 距到期天数 */
    private Integer expireDays;

    /** 0 待审 1 通过 2 驳回 */
    private Integer auditStatus;

    /** 审核意见 */
    private String auditRemark;

    /** 中心点经度 */
    private BigDecimal serviceLng;

    /** 中心点纬度 */
    private BigDecimal serviceLat;

    /** 中心点地址描述 */
    private String address;

    /** 服务半径（米） */
    private Integer serviceRadius;

    /** 平均星级 */
    private BigDecimal ratingAvg;

    /** 评价条数 */
    private Integer ratingCount;

    /** 累计接单数 */
    private Integer orderCount;

    /** 完成率（%） */
    private BigDecimal acceptRate;

    /** 技能列表 */
    private List<WorkerSkillVo> skills;

    /** 可服务时段 */
    private List<WorkerScheduleVo> schedules;
}

