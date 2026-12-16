package com.hkms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.util.List;
import lombok.Data;

/**
 * 保存可服务时段入参（整体覆盖）
 */
@Data
@Schema(description = "保存可服务时段入参")
public class WorkerScheduleSaveDto {

    /** 时段列表，至少一项 */
    @NotEmpty(message = "请至少添加一个时段")
    @Valid
    private List<Item> items;

    /** 单个时段 */
    @Data
    public static class Item {

        /** 1—7 表示周一至周日 */
        @NotNull(message = "请选择星期")
        @Min(value = 1, message = "星期只能是 1-7")
        @Max(value = 7, message = "星期只能是 1-7")
        private Integer weekday;

        /** 开始时间，前端传 HH:mm:ss */
        @NotNull(message = "请选择开始时间")
        @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d(:[0-5]\\d)?$", message = "开始时间格式应为 HH:mm")
        private String start;

        /** 结束时间，必须晚于开始时间 */
        @NotNull(message = "请选择结束时间")
        @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d(:[0-5]\\d)?$", message = "结束时间格式应为 HH:mm")
        private String end;
    }
}
