package com.hkms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.Data;

/**
 * 提交健康证入参
 */
@Data
@Schema(description = "提交健康证入参")
public class WorkerHealthCertDto {

    /** 健康证编号（模拟核验，不连官方接口） */
    @NotBlank(message = "健康证号不能为空")
    @Size(max = 64, message = "健康证号最长 64 个字符")
    private String healthCertNo;

    /** 健康证图片地址，可先调上传接口拿到 */
    private String healthCertUrl;

    /** 有效期到期日，过期后不再进入候选推荐 */
    @NotNull(message = "请选择健康证有效期")
    private LocalDate healthCertExpire;
}
