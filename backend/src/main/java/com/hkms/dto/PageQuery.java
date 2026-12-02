package com.hkms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 分页查询基类（入参）
 */
@Data
@Schema(description = "分页查询基类")
public class PageQuery {

    /** 页码，从 1 开始 */
    private Integer pageNum = 1;

    /** 每页条数，默认 10，上限 100 */
    private Integer pageSize = 10;
}

