package com.hkms.utils;

import com.hkms.config.HkProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.Getter;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

/**
 * JWT 工具类：只做两件事——签发令牌、解析令牌。
 * 令牌里只放 userId 和 roleCode，不放手机号、密码、身份证等敏感信息。
 * 密钥与有效期统一从 application.yml 的 hk.jwt.* 读取，不在代码里写死。
 */
@Component
public class JwtUtil {

    /** 自定义声明的键名：角色编码 */
    private static final String CLAIM_ROLE = "role";

    /** HMAC 签名密钥，由配置里的字符串转换而来（要求至少 32 字节） */
    private final SecretKey secretKey;

    /** 令牌有效秒数，登录返回给前端用于展示 */
    @Getter
    private final long expireSeconds;

    public JwtUtil(HkProperties properties) {
        String secret = properties.getJwt().getSecret();
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expireSeconds = properties.getJwt().getExpireSeconds();
    }

    /**
     * 签发令牌。
     *
     * @param userId   用户主键
     * @param roleCode RESIDENT / WORKER / ADMIN
     */
    public String create(Long userId, String roleCode) {
        Instant now = Instant.now();
        return Jwts.builder()
                // subject 放用户 ID，解析时一眼就能拿到是谁
                .subject(String.valueOf(userId))
                // claim 放角色，后续鉴权按角色判断
                .claim(CLAIM_ROLE, roleCode)
                // 签发时间与过期时间，jjwt 0.12 用 issuedAt / expiration
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(expireSeconds)))
                // 签名，HS256 由密钥长度自动决定
                .signWith(secretKey)
                .compact();
    }

    /**
     * 解析令牌。签名不对、格式不对、已过期都会抛 JwtException，由调用方处理。
     */
    public Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /** 从解析结果里取用户 ID（subject 存的是字符串，转回 Long） */
    public Long getUserId(Claims claims) {
        return Long.valueOf(claims.getSubject());
    }

    /** 从解析结果里取角色编码 */
    public String getRole(Claims claims) {
        return claims.get(CLAIM_ROLE, String.class);
    }
}
