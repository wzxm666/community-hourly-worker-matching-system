package com.hkms.controller;

import com.hkms.common.Result;
import com.hkms.dto.AddressSaveDto;
import com.hkms.service.AddressService;
import com.hkms.vo.AddressVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * R03—R06 居民服务地址（/api/v1 由 context-path 提供，这里不写）
 * <p>
 * 类上的 @PreAuthorize 表示：只有居民角色能调这几个接口，
 * 钟点工/管理员调会直接被拦成 40300，不会进到方法里。
 */
@Tag(name = "居民服务地址")
@RestController
@RequestMapping("/addresses")
@RequiredArgsConstructor
@PreAuthorize("hasRole('RESIDENT')")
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

    /** @PathVariable 把路径里的 {id} 绑到 addressId 上 */
    @Operation(summary = "R05 修改地址")
    @PutMapping("/{id}")
    public Result<Map<String, Long>> update(@PathVariable("id") Long id,
                                           @RequestBody @Valid AddressSaveDto dto) {
        return Result.ok(Map.of("addressId", addressService.update(id, dto)));
    }

    /** 删除成功只回 code=0，不需要返回数据 */
    @Operation(summary = "R06 删除地址")
    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable("id") Long id) {
        addressService.remove(id);
        return Result.ok();
    }
}
