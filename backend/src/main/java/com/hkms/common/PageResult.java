package com.hkms.common;

import java.util.List;
import lombok.Data;

/**
 * 统一分页返回结构
 */
@Data
public class PageResult<T> {

    private List<T> list;
    private Long total;
    private Integer pageNum;
    private Integer pageSize;
    private Integer pages;

    public static <T> PageResult<T> of(List<T> list, long total, int pageNum, int pageSize) {
        PageResult<T> p = new PageResult<>();
        p.list = list;
        p.total = total;
        p.pageNum = pageNum;
        p.pageSize = pageSize;
        p.pages = pageSize <= 0 ? 0 : (int) Math.ceil((double) total / pageSize);
        return p;
    }
}
