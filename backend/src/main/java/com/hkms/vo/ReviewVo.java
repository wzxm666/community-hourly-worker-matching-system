package com.hkms.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

/**
 * 评价（出参）
 */
@Data
@Schema(description = "评价")
public class ReviewVo {

    /** 评价 ID */
    private Long reviewId;

    /** 订单 ID */
    private Long orderId;

    /** 订单号 */
    private String orderNo;

    /** 星级 1-5 */
    private Integer score;

    /** 评价内容 */
    private String content;

    /** 标签 */
    private List<String> tags;

    /** 1 匿名 */
    private Integer isAnonymous;

    /** 评价人昵称（匿名为“匿名用户”） */
    private String residentNickname;

    /** 钟点工回复 */
    private String replyContent;

    /** 回复时间 */
    private LocalDateTime replyTime;

    /** 评价时间 */
    private LocalDateTime createdAt;
}

