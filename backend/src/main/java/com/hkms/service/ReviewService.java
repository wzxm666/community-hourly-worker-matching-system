package com.hkms.service;

import com.hkms.dto.ReviewCreateDto;
import com.hkms.vo.ReviewCreateVo;

/**
 * 评价业务
 */
public interface ReviewService {

    /** 居民对已完成订单提交评价，同时刷新钟点工的平均星级 */
    ReviewCreateVo create(ReviewCreateDto dto);
}
