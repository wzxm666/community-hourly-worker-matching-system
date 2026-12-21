package com.hkms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import lombok.Data;

/**
 * 设置接单中心与最大服务半径入参
 * <p>
 * 钟点工填中文地址；如果通过"定位当前位置"或搜索候选点选中，会顺带传来经纬度，
 * 后端优先用传来的坐标，没传再调腾讯地图按地址解析。
 */
@Data
@Schema(description = "设置接单中心与最大服务半径入参")
public class WorkerRadiusDto {

    /** 接单中心地址（中文） */
    @NotBlank(message = "请填写接单中心地址")
    private String address;

    /** 经度（定位/联想选中时前端传入，选填） */
    @DecimalMin(value = "-180", message = "经度超出合法范围")
    @DecimalMax(value = "180", message = "经度超出合法范围")
    private BigDecimal serviceLng;

    /** 纬度（定位/联想选中时前端传入，选填） */
    @DecimalMin(value = "-90", message = "纬度超出合法范围")
    @DecimalMax(value = "90", message = "纬度超出合法范围")
    private BigDecimal serviceLat;

    /** 最大服务半径（米），超出半径的需求不进入大厅和候选 */
    @NotNull(message = "请填写最大服务半径")
    @Min(value = 500, message = "服务半径不能小于 500 米")
    @Max(value = 50000, message = "服务半径不能大于 50000 米")
    private Integer serviceRadius;
}