package com.hkms.common;

/**
 * 当前登录用户的最小信息：只留鉴权要用的两个字段。
 * 用 record 写，自动生成构造器与 getter：userId()、roleCode()。
 * 注意：它的生命周期只在本线程本次请求内，别往 Redis 或全局变量里塞。
 */
public record CurrentUser(Long userId, String roleCode) {
}
