package com.hkms.common;

/**
 * 登录用户上下文：用 ThreadLocal 把"当前请求是谁"传到 Service 层，
 * 避免每个方法都多一个 userId 参数。
 * <p>
 * 铁律：过滤器里 set，finally 里 clear。Tomcat 线程是复用的，
 * 不清理会把上一个用户的身份带给下一个请求，属于严重 bug。
 */
public class UserContext {

    private static final ThreadLocal<CurrentUser> HOLDER = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(CurrentUser user) {
        HOLDER.set(user);
    }

    /** 取当前用户，未登录时返回 null */
    public static CurrentUser get() {
        return HOLDER.get();
    }

    /** 取当前用户 ID，未登录直接抛 40100，Service 里可以放心调用 */
    public static Long userId() {
        CurrentUser user = HOLDER.get();
        if (user == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        return user.userId();
    }

    /** 取当前角色编码，未登录返回 null */
    public static String roleCode() {
        CurrentUser user = HOLDER.get();
        return user == null ? null : user.roleCode();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
