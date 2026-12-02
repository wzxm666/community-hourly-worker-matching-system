package com.hkms.utils;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 口令加密工具。
 * <p>
 * 业务代码（注册、登录）请注入 SecurityConfig 里的 PasswordEncoder Bean 使用，
 * 不要在 Service 里直接 new，否则口径不统一。
 * <p>
 * 本类有两个用途：
 * 1. 提供静态方法，方便写种子脚本、单元测试；
 * 2. 提供 main 方法，命令行批量生成 BCrypt 哈希，往 schema.sql / 数据库里填演示账号。
 * <p>
 * 运行方式：java -cp ... com.hkms.utils.PasswordUtil 123456
 */
public class PasswordUtil {

    /** 全类共用一个编码器即可，BCryptPasswordEncoder 是无状态的，线程安全 */
    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder();

    private PasswordUtil() {
    }

    /** 明文 → 哈希（每次结果不同，因为盐随机） */
    public static String encode(String rawPassword) {
        return ENCODER.encode(rawPassword);
    }

    /** 校验：第一个参数是用户输入的明文，第二个是库里存的哈希 */
    public static boolean matches(String rawPassword, String encodedPassword) {
        return ENCODER.matches(rawPassword, encodedPassword);
    }

    /**
     * 命令行用法：java com.hkms.utils.PasswordUtil 123456
     * 输出一行哈希，直接粘到 SQL 的 password 字段。
     */
    public static void main(String[] args) {
        String raw = args.length > 0 ? args[0] : "123456";
        String hash = encode(raw);
        System.out.println("明文: " + raw);
        System.out.println("哈希: " + hash);
        System.out.println("自校验: " + matches(raw, hash));
    }
}
