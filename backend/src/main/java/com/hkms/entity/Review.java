package com.hkms.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 服务评价
 */
@Data
@TableName("review")
public class Review {

    /** 主键 */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 订单 ID */
    private Long orderId;

    /** 评价人 */
    private Long residentId;

    /** 被评价钟点工 */
    private Long workerId;

    /** 1—5 星 */
    private Integer score;

    /** 文字评价 */
    private String content;

    /** 标签，逗号分隔，如“准时,细致” */
    private String tags;

    /** 1 匿名展示 */
    private Integer isAnonymous;

    /** 钟点工回复 */
    private String replyContent;

    /** 回复时间 */
    private LocalDateTime replyTime;

    /** 评价时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}

