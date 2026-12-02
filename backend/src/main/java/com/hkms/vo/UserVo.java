package com.hkms.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 当前用户资料（出参）
 */
@Data
@Schema(description = "当前用户资料")
public class UserVo {

    /** 用户 ID */
    private Long userId;

    /** 手机号（脱敏） */
    private String phone;

    /** 昵称 */
    private String nickname;

    /** 头像 */
    private String avatar;

    /** 0 未知 1 男 2 女 */
    private Integer gender;

    /** 1 正常 0 禁用 */
    private Integer status;

    /** 角色编码 */
    private String roleCode;

    /** 角色名称 */
    private String roleName;
}

