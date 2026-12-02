package com.hkms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.Data;

/**
 * 新增/编辑地址入参（入参）
 */
@Data
@Schema(description = "新增/编辑地址入参")
public class AddressSaveDto {

    /** 联系人 */
    @NotBlank(message = "联系人不能为空")
    @Size(max = 32, message = "联系人最长 32 个字符")
    private String contactName;

    /** 联系电话 */
    @NotBlank(message = "联系电话不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "联系电话格式不正确")
    private String contactPhone;

    /** 行政区/小区 */
    @NotBlank(message = "区域不能为空")
    @Size(max = 64, message = "区域最长 64 个字符")
    private String region;

    /** 详细地址（门牌号） */
    @NotBlank(message = "详细地址不能为空")
    @Size(max = 200, message = "详细地址最长 200 个字符")
    private String detail;

    /** 经度 */
    @NotNull(message = "请填写经度")
    @DecimalMin(value = "-180", message = "经度超出合法范围")
    @DecimalMax(value = "180", message = "经度超出合法范围")
    private BigDecimal lng;

    /** 纬度 */
    @NotNull(message = "请填写纬度")
    @DecimalMin(value = "-90", message = "纬度超出合法范围")
    @DecimalMax(value = "90", message = "纬度超出合法范围")
    private BigDecimal lat;

    /** 是否默认地址：1 是 0 否 */
    @Min(0)
    @Max(1)
    private Integer isDefault;
}

