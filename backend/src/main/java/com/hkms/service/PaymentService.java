package com.hkms.service;

import com.hkms.dto.PaymentDto;
import com.hkms.vo.PaymentVo;

/**
 * 支付业务：本系统不接真实支付渠道，只做“模拟支付”，
 * 目的是把订单从"待支付"推进到"待服务"，并留下一条可查的流水。
 */
public interface PaymentService {

    /** 模拟支付：写流水 + 改订单状态 */
    PaymentVo mockPay(PaymentDto dto);
}
