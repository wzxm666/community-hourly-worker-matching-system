package com.hkms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hkms.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;

/**
 * 账号表 Mapper（查昵称、头像用）
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {
}
