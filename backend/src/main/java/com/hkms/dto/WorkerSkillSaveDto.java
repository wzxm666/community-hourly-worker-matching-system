package com.hkms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.Data;

/**
 * 保存钟点工技能入参（整体覆盖：传什么就是什么，没传的视为删除）
 */
@Data
@Schema(description = "保存钟点工技能入参")
public class WorkerSkillSaveDto {

    /** 技能列表，至少一项 */
    @NotEmpty(message = "请至少选择一项技能")
    @Valid
    private List<Item> items;

    /** 单项技能 */
    @Data
    public static class Item {

        /** 服务项目 ID */
        @NotNull(message = "请选择服务项目")
        private Long skillId;

        /** 1 初级 2 中级 3 高级 */
        @NotNull(message = "请选择熟练等级")
        @Min(value = 1, message = "熟练等级只能是 1-3")
        @Max(value = 3, message = "熟练等级只能是 1-3")
        private Integer skillLevel;

        /** 证书图片地址，可不填 */
        private String certUrl;
    }
}
