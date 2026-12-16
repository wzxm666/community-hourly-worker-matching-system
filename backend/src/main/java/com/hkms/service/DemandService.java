package com.hkms.service;

import com.hkms.common.PageResult;
import com.hkms.dto.DemandCreateDto;
import com.hkms.dto.DemandQueryDto;
import com.hkms.dto.HallQueryDto;
import com.hkms.vo.CandidateListVo;
import com.hkms.vo.DemandCreateVo;
import com.hkms.vo.DemandVo;
import com.hkms.vo.HallDemandVo;

/**
 * 居民需求业务
 */
public interface DemandService {

    /** 发布需求，返回单号、主键、时长 */
    DemandCreateVo create(DemandCreateDto dto);

    /** 我的需求分页列表 */
    PageResult<DemandVo> pageMine(DemandQueryDto query);

    /** 钟点工接单大厅（只看自己服务半径内的待接需求） */
    PageResult<HallDemandVo> pageHall(HallQueryDto query);

    /** 某条需求的候选钟点工推荐 */
    CandidateListVo candidates(Long demandId, Boolean refresh);
}
