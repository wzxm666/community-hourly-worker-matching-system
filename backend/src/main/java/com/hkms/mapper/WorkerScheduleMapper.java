package com.hkms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hkms.entity.WorkerSchedule;
import org.apache.ibatis.annotations.Mapper;

/**
 * WorkerSchedule 的数据访问层
 * <p>
 * 继承 BaseMapper 就自动拥有 insert / deleteById / updateById / selectById /
 * selectList / selectPage 等常用方法，不用自己写 SQL。
 * 需要复杂 SQL 时再在 resources/mapper 下加同名 xml。
 */
@Mapper
public interface WorkerScheduleMapper extends BaseMapper<WorkerSchedule> {

}