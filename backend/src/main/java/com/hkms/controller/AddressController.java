package com.hkms.controller;

import com.hkms.common.Result;
import com.hkms.dto.AddressSaveDto;
import com.hkms.service.AddressService;
import com.hkms.vo.AddressVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/** R03 / R04 居民服务地址（/api/v1 由 context-path 提供，这里不写） */
@Tag(name = "居民服务地址")
@RestController
@RequestMapping("/addresses")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;

    /** 查列表包一层 list，和 GET /skills 同一种结构 */
    @Operation(summary = "R03 我的地址列表")
    @GetMapping
    public Result<Map<String, List<AddressVo>>> list() {
        return Result.ok(Map.of("list", addressService.listMine()));
    }

    /** @Valid 触发 DTO 校验，失败由 GlobalExceptionHandler 统一转 40001 */
    @Operation(summary = "R04 新增地址")
    @PostMapping
    public Result<Map<String, Long>> add(@RequestBody @Valid AddressSaveDto dto) {
        return Result.ok(Map.of("addressId", addressService.add(dto)));
    }
}
