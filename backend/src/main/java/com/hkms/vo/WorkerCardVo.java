package com.hkms.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.util.List;
import lombok.Data;

/**
 * 钟点工卡片（公开档案）（出参）
 */
@Data
@Schema(description = "钟点工卡片（公开档案）")
public class WorkerCardVo {

    /** 钟点工档案 ID */
    private Long workerId;

    /** 昵称 */
    private String nickname;

    /** 头像 */
    private String avatar;

    /** 技能标签 */
    private List<String> skillTags;

    /** 平均星级 */
    private BigDecimal ratingAvg;

    /** 评价条数 */
    private Integer ratingCount;

    /** 从业年限 */
    private Integer workYears;

    /** 服务半径（米） */
    private Integer serviceRadius;

    /** 接单中心点地址描述 */
    private String address;
}

