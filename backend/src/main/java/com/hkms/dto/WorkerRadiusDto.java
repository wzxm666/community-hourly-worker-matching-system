package com.hkms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 设置接单中心与最大服务半径入参
 * <p>
 * 钟点工只填中文地址，后端自动调腾讯地图换成经纬度存库。
 */
@Data
@Schema(description = "设置接单中心与最大服务半径入参")
public class WorkerRadiusDto {

    /** 接单中心地址（中文），后端自动解析成经纬度 */
    @NotBlank(message = "请填写接单中心地址")
    private String address;

    /** 最大服务半径（米），超出半径的需求不进入大厅和候选 */
    @NotNull(message = "请填写最大服务半径")
    @Min(value = 500, message = "服务半径不能小于 500 米")
    @Max(value = 50000, message = "服务半径不能大于 50000 米")
    private Integer serviceRadius;
}