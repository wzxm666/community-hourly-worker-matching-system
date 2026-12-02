package com.hkms.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 确认完成结果（出参）
 */
@Data
@Schema(description = "确认完成结果")
public class OrderFinishVo {

    /** 固定 4 已完成 */
    private Integer orderStatus;

    /** 服务完成时间 */
    private LocalDateTime finishTime;
}

