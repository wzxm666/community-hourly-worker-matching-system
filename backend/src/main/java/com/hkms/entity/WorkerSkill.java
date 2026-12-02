package com.hkms.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 钟点工技能
 */
@Data
@TableName("worker_skill")
public class WorkerSkill {

    /** 主键 */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 钟点工档案 ID */
    private Long workerId;

    /** 服务项目 ID */
    private Long skillId;

    /** 1 初级 2 中级 3 高级 */
    private Integer skillLevel;

    /** 相关证书图片 */
    private String certUrl;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}

