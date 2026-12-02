package com.hkms.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 可服务时段（出参）
 */
@Data
@Schema(description = "可服务时段")
public class WorkerScheduleVo {

    /** 时段 ID */
    private Long id;

    /** 1—7 */
    private Integer weekday;

    /** HH:mm */
    private String startTime;

    /** HH:mm */
    private String endTime;

    /** 1 生效 0 停用 */
    private Integer status;
}

