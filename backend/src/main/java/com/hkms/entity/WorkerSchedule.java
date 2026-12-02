package com.hkms.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import java.time.LocalTime;
import lombok.Data;

/**
 * 钟点工可服务时段
 */
@Data
@TableName("worker_schedule")
public class WorkerSchedule {

    /** 主键 */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 钟点工档案 ID */
    private Long workerId;

    /** 1—7 表示周一至周日 */
    private Integer weekday;

    /** 时段开始 */
    private LocalTime startTime;

    /** 时段结束，须大于开始 */
    private LocalTime endTime;

    /** 1 生效 0 停用 */
    private Integer status;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}

