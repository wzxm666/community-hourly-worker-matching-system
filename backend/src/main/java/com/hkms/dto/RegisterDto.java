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
 * 注册入参（入参）
 */
@Data
@Schema(description = "注册入参")
public class RegisterDto {

    /** 手机号 */
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    /** 口令 */
    @NotBlank(message = "口令不能为空")
    @Size(min = 6, max = 20, message = "口令长度需为 6-20 位")
    private String password;

    /** 角色编码：RESIDENT / WORKER */
    @NotBlank(message = "请选择注册身份")
    private String roleCode;

    /** 验证码（模拟下发） */
    @NotBlank(message = "验证码不能为空")
    private String smsCode;
}

