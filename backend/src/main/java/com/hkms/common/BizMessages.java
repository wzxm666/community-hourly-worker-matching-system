package com.hkms.common;

/**
 * 业务提示文案常量。
 * <p>
 * 为什么要单独一个类：错误文案以前散落在各个 Service 里（"手机号已注册"、"验证码不能为空"…），
 * 改一句话要全项目搜字符串，还容易出现同一个含义两种写法。集中到这里以后：
 * 1. 前端提示语统一，产品改文案只动一个文件；
 * 2. Service 里只写 BizMessages.PHONE_EXISTS，一眼能看出这是业务约定，不是随手编的话；
 * 3. 和 ErrorCode 分工清晰——ErrorCode 管"错误码 + 通用含义"，这里管"具体场景怎么说"。
 * <p>
 * 注意：这里只放文案，不放错误码。新增一种错误（要前端做不同处理的），才去 ErrorCode 加码。
 */
public final class BizMessages {

    private BizMessages() {
    }

    // ---------- 认证 ----------
    /** 手机号重复 */
    public static final String PHONE_EXISTS = "手机号已注册";
    /** 注册身份不在白名单 */
    public static final String ROLE_INVALID = "注册身份不合法";
    /** 模拟验证码为空 */
    public static final String SMS_CODE_EMPTY = "验证码不能为空";
    /** 登录失败（手机号不存在、密码错、账号禁用统一用这句，防手机号枚举） */
    public static final String LOGIN_FAILED = "手机号或密码错误";
}
