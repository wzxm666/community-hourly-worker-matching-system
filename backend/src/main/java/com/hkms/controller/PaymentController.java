package com.hkms.controller;

import com.hkms.common.Result;
import com.hkms.dto.PaymentDto;
import com.hkms.service.PaymentService;
import com.hkms.vo.PaymentVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * R14 模拟支付
 */
@Tag(name = "支付")
@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
@PreAuthorize("hasRole('RESIDENT')")
public class PaymentController {

    private final PaymentService paymentService;

    /** 路径带 mock 是故意的：一眼能看出这不是真支付 */
    @Operation(summary = "R14 模拟支付")
    @PostMapping("/mock")
    public Result<PaymentVo> mockPay(@RequestBody @Valid PaymentDto dto) {
        return Result.ok(paymentService.mockPay(dto));
    }
}
