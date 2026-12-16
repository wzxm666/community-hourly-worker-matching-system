package com.hkms.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 需求—服务项目关联表
 * <p>
 * 一个需求可以选多个服务项目，所以单独用一张表存"这条需求要哪些技能"，
 * 而不是在 demand 表里塞一个字符串。这样按技能筛选需求时可以直接用 SQL 关联。
 */
@Data
@TableName("demand_skill")
public class DemandSkill {

    /** 主键 */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 需求单 ID */
    private Long demandId;

    /** 服务项目 ID */
    private Long skillId;

    /** 创建时间，插入时自动填 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
