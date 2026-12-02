package com.hkms.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import lombok.Data;

/**
 * 服务项目（出参）
 */
@Data
@Schema(description = "服务项目")
public class SkillVo {

    /** 项目 ID */
    private Long id;

    /** 项目编码 */
    private String code;

    /** 项目名称 */
    private String name;

    /** 分类 */
    private String category;

    /** 参考单价 */
    private BigDecimal basePrice;

    /** 计费单位 */
    private String unit;

    /** 服务内容说明 */
    private String description;

    /** 排序 */
    private Integer sort;
}

