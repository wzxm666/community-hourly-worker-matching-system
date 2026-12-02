package com.hkms.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import lombok.Data;

/**
 * 服务地址（出参）
 */
@Data
@Schema(description = "服务地址")
public class AddressVo {

    /** 地址 ID */
    private Long id;

    /** 联系人 */
    private String contactName;

    /** 联系电话 */
    private String contactPhone;

    /** 行政区/小区 */
    private String region;

    /** 详细地址 */
    private String detail;

    /** 经度 */
    private BigDecimal lng;

    /** 纬度 */
    private BigDecimal lat;

    /** 1 默认地址 */
    private Integer isDefault;
}

