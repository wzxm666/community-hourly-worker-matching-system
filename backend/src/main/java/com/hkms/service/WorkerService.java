package com.hkms.service;

import com.hkms.common.PageResult;
import com.hkms.dto.PageQuery;
import com.hkms.vo.WorkerCardVo;

/**
 * 钟点工档案服务
 */
public interface WorkerService {

    /** R02 分页查询平台钟点工卡片 */
    PageResult<WorkerCardVo> getWorkerListByPage(PageQuery query);
}
