package com.hkms.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hkms.common.BizException;
import com.hkms.common.BizMessages;
import com.hkms.common.ErrorCode;
import com.hkms.common.UserContext;
import com.hkms.config.HkProperties;
import com.hkms.dto.LoginDto;
import com.hkms.dto.RegisterDto;
import com.hkms.entity.SysUser;
import com.hkms.entity.WorkerProfile;
import com.hkms.mapper.SysUserMapper;
import com.hkms.mapper.WorkerProfileMapper;
import com.hkms.service.AuthService;
import com.hkms.utils.JwtUtil;
import com.hkms.vo.LoginVo;
import com.hkms.vo.UserVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 认证服务实现：注册、登录、当前用户。
 * 口令统一走 BCrypt：库里存哈希，登录时用 matches 校验，绝不比较明文。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    /** 允许自助注册的角色，管理员只能由数据库初始化 */
    private static final String ROLE_RESIDENT = "RESIDENT";
    private static final String ROLE_WORKER = "WORKER";

    private final SysUserMapper userMapper;
    private final WorkerProfileMapper workerProfileMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final HkProperties properties;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserVo register(RegisterDto dto) {
        // 1. 手机号查重：库里有唯一索引，但先查一次能给出友好的业务提示
        if (userMapper.selectOne(Wrappers.<SysUser>lambdaQuery().eq(SysUser::getPhone, dto.getPhone())) != null) {
            throw new BizException(ErrorCode.PARAM_ERROR, BizMessages.PHONE_EXISTS);
        }

        // 2. 身份白名单：不校验的话，请求里传 roleCode=ADMIN 就能把自己注册成管理员
        if (!ROLE_RESIDENT.equals(dto.getRoleCode()) && !ROLE_WORKER.equals(dto.getRoleCode())) {
            throw new BizException(ErrorCode.PARAM_ERROR, BizMessages.ROLE_INVALID);
        }

        // 3. 验证码为模拟下发：这里只做"非空"校验，答辩时说明未接短信通道
        if (!StringUtils.hasText(dto.getSmsCode())) {
            throw new BizException(ErrorCode.PARAM_ERROR, BizMessages.SMS_CODE_EMPTY);
        }

        // 4. 组装用户：手机号是唯一标识，也是登录依据（用户名那一列已删除，不做双登录）
        SysUser user = new SysUser();
        user.setPhone(dto.getPhone());
        // 明文口令 → BCrypt 哈希（每次盐不同，同一个人两次注册哈希也不一样）
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        // 昵称不在注册表单里，统一按手机号后四位生成，后续可在个人资料里改
        user.setNickname("用户" + dto.getPhone().substring(dto.getPhone().length() - 4));
        user.setGender(0);
        user.setRoleCode(dto.getRoleCode());
        user.setCreatedAt(LocalDateTime.now());
        user.setStatus(1);
        userMapper.insert(user);   // 自增主键会回填到 user.getId()

        // 5. 钟点工必须顺手建档，否则审核列表、接单大厅都查不到这个人
        if (ROLE_WORKER.equals(dto.getRoleCode())) {
            WorkerProfile profile = new WorkerProfile();
            profile.setUserId(user.getId());
            profile.setAuditStatus(0);
            profile.setRatingAvg(new BigDecimal("5.00"));
            profile.setRatingCount(0);
            profile.setOrderCount(0);
            profile.setWorkYears(0);
            profile.setServiceRadius(properties.getWorker().getDefaultRadius());
            workerProfileMapper.insert(profile);
        }

        log.info("注册成功 userId={} role={} phone={}", user.getId(), dto.getRoleCode(), maskPhone(dto.getPhone()));
        return toVo(user);
    }

    @Override
    public LoginVo login(LoginDto dto) {
        // 1. 按手机号取用户（逻辑删除的会被 MP 自动过滤掉）
        SysUser user = userMapper.selectOne(
                Wrappers.<SysUser>lambdaQuery().eq(SysUser::getPhone, dto.getPhone()));

        // 2. 用户不存在 / 被禁用，统一提示，避免被拿来探测哪些手机号注册过
        if (user == null || user.getStatus() == null || user.getStatus() == 0) {
            throw new BizException(ErrorCode.USER_DISABLED);
        }

        // 3. 校验密码：matches 内部会从哈希里取出盐再算一遍，不要自己算 MD5
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BizException(ErrorCode.USER_DISABLED, BizMessages.LOGIN_FAILED);
        }

        // 4. 记录最近登录时间（update-strategy: not_null，只更新这一列）
        user.setLastLoginTime(LocalDateTime.now());
        userMapper.updateById(user);

        // 5. 签发令牌并组装返回
        LoginVo vo = new LoginVo();
        vo.setToken(jwtUtil.create(user.getId(), user.getRoleCode()));
        vo.setUserId(user.getId());
        vo.setRoleCode(user.getRoleCode());
        vo.setNickname(user.getNickname());
        vo.setExpiresIn(jwtUtil.getExpireSeconds());
        log.info("登录成功 userId={} role={}", user.getId(), user.getRoleCode());
        return vo;
    }

    @Override
    public UserVo me() {
        // userId 来自过滤器写入的 ThreadLocal，未登录时这里会直接抛 40100
        Long userId = UserContext.userId();
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        return toVo(user);
    }

    /** 实体 → 出参：只放能公开的字段，password 一律不带 */
    private UserVo toVo(SysUser user) {
        UserVo vo = new UserVo();
        vo.setUserId(user.getId());
        vo.setPhone(maskPhone(user.getPhone()));
        vo.setNickname(user.getNickname());
        vo.setAvatar(user.getAvatar());
        vo.setGender(user.getGender());
        vo.setStatus(user.getStatus());
        vo.setRoleCode(user.getRoleCode());
        vo.setRoleName(roleName(user.getRoleCode()));
        return vo;
    }

    /** 手机号脱敏：138****0001 */
    private String maskPhone(String phone) {
        if (phone == null || phone.length() < 8) {
            return phone;
        }
        return phone.replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2");
    }

    /** 角色编码 → 中文名，简化后没有角色表，映射写在这里 */
    private String roleName(String roleCode) {
        if (roleCode == null) {
            return null;
        }
        return switch (roleCode) {
            case ROLE_RESIDENT -> "居民用户";
            case ROLE_WORKER -> "钟点工";
            case "ADMIN" -> "平台管理员";
            default -> roleCode;
        };
    }
}
