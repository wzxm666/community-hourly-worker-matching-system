package com.hkms.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hkms.common.BizException;
import com.hkms.common.BizMessages;
import com.hkms.common.ErrorCode;
import com.hkms.common.UserContext;
import com.hkms.dto.PaymentDto;
import com.hkms.entity.PaymentRecord;
import com.hkms.entity.ServiceOrder;
import com.hkms.mapper.PaymentRecordMapper;
import com.hkms.mapper.ServiceOrderMapper;
import com.hkms.service.PaymentService;
import com.hkms.vo.PaymentVo;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 模拟支付实现
 * <p>
 * 没有对接微信/支付宝，全部是"假成功"：
 * 直接插一条 status=1（成功）的支付流水，生成一个 MOCK 开头的假交易号，然后把订单改成待服务。
 * 论文里要写明：支付与退款均为模拟，不涉及真实资金。
 */
@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRecordMapper paymentMapper;
    private final ServiceOrderMapper orderMapper;

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("yyyyMMdd");

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PaymentVo mockPay(PaymentDto dto) {
        Long userId = UserContext.userId();

        // 1. 订单必须是自己下的，而且还在待支付
        ServiceOrder order = orderMapper.selectById(dto.getOrderId());
        if (order == null || !userId.equals(order.getResidentId())) {
            throw new BizException(ErrorCode.PARAM_ERROR, BizMessages.ORDER_NOT_FOUND);
        }
        if (!Integer.valueOf(1).equals(order.getOrderStatus())) {
            throw new BizException(ErrorCode.ORDER_STATUS_ERROR, BizMessages.ORDER_NOT_UNPAID);
        }

        LocalDateTime now = LocalDateTime.now();

        // 2. 先插流水（流水号同样等自增 ID 出来再补）
        PaymentRecord record = new PaymentRecord();
        record.setPayNo("TMP" + System.nanoTime());
        record.setOrderId(order.getId());
        record.setPayerId(userId);
        record.setAmount(order.getAmount());
        record.setChannel(dto.getChannel());
        record.setStatus(1);                                   // 模拟支付直接成功
        record.setMockTradeNo("MOCK" + System.currentTimeMillis());
        record.setPayTime(now);
        record.setRemark("模拟支付，不产生真实扣款");
        paymentMapper.insert(record);

        String payNo = "PAY" + LocalDate.now().format(DAY) + String.format("%04d", record.getId());
        record.setPayNo(payNo);
        paymentMapper.updateById(record);

        // 3. 改订单：支付状态 1 已支付，订单状态 2 待服务
        //    带 order_status = 1 条件，防止同时点两次支付生成两条有效流水
        int rows = orderMapper.update(null, Wrappers.<ServiceOrder>lambdaUpdate()
                .eq(ServiceOrder::getId, order.getId())
                .eq(ServiceOrder::getOrderStatus, 1)
                .set(ServiceOrder::getPayStatus, 1)
                .set(ServiceOrder::getOrderStatus, 2));
        if (rows == 0) {
            throw new BizException(ErrorCode.ORDER_STATUS_ERROR, BizMessages.ORDER_STATUS_CHANGED);
        }

        PaymentVo vo = new PaymentVo();
        vo.setPayNo(payNo);
        vo.setPayStatus(1);
        vo.setOrderStatus(2);
        vo.setMockTradeNo(record.getMockTradeNo());
        vo.setAmount(record.getAmount());
        vo.setChannel(record.getChannel());
        vo.setPayTime(now);
        vo.setRemark(record.getRemark());
        return vo;
    }
}
