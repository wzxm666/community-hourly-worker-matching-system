package com.hkms.service;

import com.hkms.dto.LoginDto;
import com.hkms.dto.RegisterDto;
import com.hkms.vo.LoginVo;
import com.hkms.vo.UserVo;

/**
 * 认证服务：注册、登录、查询当前用户。
 */
public interface AuthService {

    /** 注册（居民 / 钟点工） */
    UserVo register(RegisterDto dto);

    /** 登录，返回令牌与用户基本信息 */
    LoginVo login(LoginDto dto);

    /** 当前登录人资料（A03 /users/me） */
    UserVo me();
}
