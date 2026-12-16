package com.hkms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 钟点工推进订单状态入参
 * <p>
 * 只允许两个动作，避免前端随便传个数字就改状态：
 * START  = 开始服务（2 待服务 → 3 服务中）
 * FINISH = 提交完成（3 服务中 → 4 已完成）
 */
@Data
@Schema(description = "钟点工推进订单状态入参")
public class OrderActionDto {

    /** START 或 FINISH */
    @NotBlank(message = "请指定操作动作")
    @Pattern(regexp = "^START$|^FINISH$", message = "操作动作只能是 START 或 FINISH")
    private String action;
}
