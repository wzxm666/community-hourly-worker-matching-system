package com.hkms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 钟点工身份信息入参（入参）
 */
@Data
@Schema(description = "钟点工身份信息入参")
public class WorkerProfileSaveDto {

    /** 真实姓名 */
    @NotBlank(message = "真实姓名不能为空")
    @Size(max = 32, message = "姓名最长 32 个字符")
    private String realName;

    /** 身份证号（18 位） */
    @NotBlank(message = "身份证号不能为空")
    @Pattern(regexp = "^(\\d{17}[0-9Xx])$", message = "身份证号格式不正确")
    private String idCardNo;

    /** 出生年份 */
    @Min(1940)
    @Max(2010)
    private Integer birthYear;

    /** 性别：0 未知 1 男 2 女 */
    @Min(0)
    @Max(2)
    private Integer gender;

    /** 个人简介 */
    @Size(max = 500, message = "个人简介最长 500 个字符")
    private String intro;
}

