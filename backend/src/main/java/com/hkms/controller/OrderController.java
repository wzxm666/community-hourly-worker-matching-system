package com.hkms.controller;

import com.hkms.common.PageResult;
import com.hkms.common.Result;
import com.hkms.dto.OrderCancelDto;
import com.hkms.dto.OrderCreateDto;
import com.hkms.dto.OrderQueryDto;
import com.hkms.service.OrderService;
import com.hkms.utils.DistributedLock;
import com.hkms.vo.OrderCancelVo;
import com.hkms.vo.OrderCreateVo;
import com.hkms.vo.OrderFinishVo;
import com.hkms.vo.OrderVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * R10—R13 订单相关
 * <p>
 * 注意：订单列表居民和钟点工都要看，所以这个类不能整类限定居民角色，
 * 只在需要限定角色的方法上单独加 @PreAuthorize。
 */
@Tag(name = "订单")
@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final DistributedLock distributedLock;

    /** R10 居民下单（用 Redis 分布式锁防止同一需求被重复提交生成两笔订单） */
    @Operation(summary = "R10 邀请下单")
    @PostMapping
    @PreAuthorize("hasRole('RESIDENT')")
    public Result<OrderCreateVo> create(@RequestBody @Valid OrderCreateDto dto) {
        return Result.ok(distributedLock.executeWithLock(
                "hk:lock:demand:order:" + dto.getDemandId(),
                2, 15,
                () -> orderService.create(dto)));
    }

    /** R11 我的订单：居民返回自己下的单，钟点工返回自己接的单 */
    @Operation(summary = "R11 我的订单列表")
    @GetMapping
    public Result<PageResult<OrderVo>> list(OrderQueryDto query) {
        return Result.ok(orderService.pageMine(query));
    }

    /** R12 取消订单 */
    @Operation(summary = "R12 取消订单")
    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasRole('RESIDENT')")
    public Result<OrderCancelVo> cancel(@PathVariable("id") Long id,
                                       @RequestBody(required = false) OrderCancelDto dto) {
        // 取消原因可以不填，所以 body 允许为空
        return Result.ok(orderService.cancel(id, dto == null ? new OrderCancelDto() : dto));
    }

    /** R13 确认完成 */
    @Operation(summary = "R13 确认服务完成")
    @PutMapping("/{id}/finish")
    @PreAuthorize("hasRole('RESIDENT')")
    public Result<OrderFinishVo> finish(@PathVariable("id") Long id) {
        return Result.ok(orderService.finish(id));
    }
}
