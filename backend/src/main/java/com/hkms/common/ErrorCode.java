package com.hkms.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 业务错误码，与《后端开发需求说明书》附录 A 一致
 */
@Getter
@AllArgsConstructor
public enum ErrorCode {

    SUCCESS(0, "操作成功"),
    PARAM_ERROR(40001, "参数校验失败"),
    USER_DISABLED(40010, "用户不存在或已禁用"),
    DEMAND_STATUS_ERROR(40020, "需求状态不允许该操作"),
    TIME_CONFLICT(40021, "服务时段冲突"),
    QUALIFICATION_INVALID(40030, "资质未通过审核或健康证已过期"),
    ORDER_STATUS_ERROR(40040, "订单状态不允许该操作"),
    MOCK_PAY_ERROR(40050, "模拟支付失败"),
    UNAUTHORIZED(40100, "未登录或令牌失效"),
    FORBIDDEN(40300, "无权限访问"),
    SYSTEM_ERROR(50000, "服务端异常");

    private final Integer code;
    private final String message;
}
