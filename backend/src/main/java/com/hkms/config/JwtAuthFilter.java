package com.hkms.config;

import com.hkms.common.CurrentUser;
import com.hkms.common.UserContext;
import com.hkms.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * JWT 鉴权过滤器：每个请求进来先看 Authorization 头。
 * <p>
 * 有合法令牌 → 解析出 userId/roleCode，写入 SecurityContext（供 Spring Security 判断是否登录）
 * 同时写入 UserContext（供 Service 层直接取当前用户）。
 * 没令牌或解析失败 → 什么都不做，交给 SecurityConfig 的登录入口返回 40100。
 * <p>
 * 注意：OncePerRequestFilter 保证一次请求只走一遍，避免异步/转发时重复解析。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final HkProperties properties;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader(properties.getToken().getHeader());
        String prefix = properties.getToken().getPrefix();

        // 1. 只有"Bearer xxx"这种格式才尝试解析
        if (header != null && header.startsWith(prefix)) {
            try {
                Claims claims = jwtUtil.parse(header.substring(prefix.length()).trim());
                Long userId = jwtUtil.getUserId(claims);
                String roleCode = jwtUtil.getRole(claims);

                // 2. 写进 ThreadLocal，Service 里 UserContext.userId() 就能拿到
                UserContext.set(new CurrentUser(userId, roleCode));

                // 3. 写进 SecurityContext，让 Spring Security 认为"已认证"
                //    权限名统一加 ROLE_ 前缀，后续可用 @PreAuthorize("hasRole('ADMIN')")
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        userId, null, List.of(new SimpleGrantedAuthority("ROLE_" + roleCode)));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } catch (Exception e) {
                // 令牌过期/被篡改：不抛异常，只是不认证，最终由入口点返回 40100
                log.debug("令牌解析失败: {}", e.getMessage());
            }
        }

        try {
            filterChain.doFilter(request, response);
        } finally {
            // 4. 线程复用，必须清理，否则下一个请求会带着上一个用户的身份
            UserContext.clear();
            SecurityContextHolder.clearContext();
        }
    }
}
