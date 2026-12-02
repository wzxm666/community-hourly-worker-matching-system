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
 * 服务项目字典
 */
@Data
@TableName("skill")
public class Skill {

    /** 主键 */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 项目编码，如 CLEAN_BASIC */
    private String code;

    /** 项目名称，如“日常保洁” */
    private String name;

    /** 分类：保洁 / 清洗 / 照料 / 烹饪 / 其他 */
    private String category;

    /** 参考单价（元） */
    private BigDecimal basePrice;

    /** 计费单位 */
    private String unit;

    /** 服务内容说明 */
    private String description;

    /** 展示排序 */
    private Integer sort;

    /** 1 上架 0 下架 */
    private Integer status;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}

