package com.hkms.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 系统用户
 */
@Data
@TableName("sys_user")
public class SysUser {

    /** 主键 */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 手机号，唯一，登录与联系使用 */
    private String phone;

    /** BCrypt 加盐哈希后的口令 */
    private String password;

    /** 昵称，展示用 */
    private String nickname;

    /** 头像地址 */
    private String avatar;

    /** 0 未知 1 男 2 女 */
    private Integer gender;

    /** 角色编码：RESIDENT / WORKER / ADMIN（简化设计直接存用户表） */
    private String roleCode;

    /** 1 正常 0 禁用 */
    private Integer status;

    /** 最近登录时间 */
    private LocalDateTime lastLoginTime;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    /** 逻辑删除标记，0 未删 1 已删 */
    @TableLogic
    private Integer deleted;
}

