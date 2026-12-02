package com.hkms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hkms.entity.WorkerProfile;
import org.apache.ibatis.annotations.Mapper;

/**
 * 钟点工档案 Mapper（单表操作直接用 MyBatis-Plus 自带方法）
 */
@Mapper
public interface WorkerProfileMapper extends BaseMapper<WorkerProfile> {
}
