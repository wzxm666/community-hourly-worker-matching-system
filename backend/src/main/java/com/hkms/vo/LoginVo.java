package com.hkms.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 登录返回（出参）
 */
@Data
@Schema(description = "登录返回")
public class LoginVo {

    /** JWT，放入 Authorization: Bearer */
    private String token;

    /** 用户 ID */
    private Long userId;

    /** RESIDENT / WORKER / ADMIN */
    private String roleCode;

    /** 昵称 */
    private String nickname;

    /** 令牌有效秒数 */
    private Long expiresIn;
}

