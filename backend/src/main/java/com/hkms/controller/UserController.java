package com.hkms.controller;

import com.hkms.common.Result;
import com.hkms.service.AuthService;
import com.hkms.vo.UserVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户接口（当前只有 A03 取当前登录人）。
 */
@Tag(name = "A 认证")
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final AuthService authService;

    /** A03 当前登录人资料：前端刷新页面时用它恢复用户信息 */
    @Operation(summary = "当前登录人资料")
    @GetMapping("/me")
    public Result<UserVo> me() {
        return Result.ok(authService.me());
    }
}
