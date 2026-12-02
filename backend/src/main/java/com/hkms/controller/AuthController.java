package com.hkms.controller;

import com.hkms.common.Result;
import com.hkms.dto.LoginDto;
import com.hkms.dto.RegisterDto;
import com.hkms.service.AuthService;
import com.hkms.vo.LoginVo;
import com.hkms.vo.UserVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证接口。
 * 路径不要再写 /api/v1：application.yml 已配 context-path=/api/v1，
 * 写了会变成 /api/v1/api/v1/auth/login。
 */
@Tag(name = "A 认证")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /** A01 注册 */
    @Operation(summary = "注册（居民 / 钟点工）")
    @PostMapping("/register")
    public Result<UserVo> register(@Valid @RequestBody RegisterDto dto) {
        return Result.ok(authService.register(dto));
    }

    /** A02 登录 */
    @Operation(summary = "登录，返回 JWT")
    @PostMapping("/login")
    public Result<LoginVo> login(@Valid @RequestBody LoginDto dto) {
        return Result.ok(authService.login(dto));
    }
}
