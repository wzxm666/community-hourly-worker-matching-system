package com.hkms.controller;

import com.hkms.common.PageResult;
import com.hkms.common.Result;
import com.hkms.dto.DemandCreateDto;
import com.hkms.dto.DemandQueryDto;
import com.hkms.service.DemandService;
import com.hkms.vo.CandidateListVo;
import com.hkms.vo.DemandCreateVo;
import com.hkms.vo.DemandVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * R07—R09 需求发布、我的需求、候选推荐
 * <p>
 * 这三个接口都是居民用的，所以整类限定 RESIDENT 角色。
 * 钟点工看接单大厅的接口在 WorkerController（GET /worker/demands）。
 */
@Tag(name = "需求与推荐")
@RestController
@RequestMapping("/demands")
@RequiredArgsConstructor
@PreAuthorize("hasRole('RESIDENT')")
public class DemandController {

    private final DemandService demandService;

    /** R07 发布需求：请求体是 DemandCreateDto，成功返回需求单号和主键 */
    @Operation(summary = "R07 发布需求")
    @PostMapping
    public Result<DemandCreateVo> create(@RequestBody @Valid DemandCreateDto dto) {
        return Result.ok(demandService.create(dto));
    }

    /** R08 我的需求分页：?pageNum=1&pageSize=10&status=0 */
    @Operation(summary = "R08 我的需求列表")
    @GetMapping
    public Result<PageResult<DemandVo>> list(DemandQueryDto query) {
        // GET 请求参数直接绑定到 DTO 的同名字段，不用 @RequestParam 一个个接
        return Result.ok(demandService.pageMine(query));
    }

    /** R09 候选推荐：refresh=true 表示重新计算（本实现每次都是实时算，参数只为接口对齐） */
    @Operation(summary = "R09 候选钟点工推荐")
    @GetMapping("/{id}/candidates")
    public Result<CandidateListVo> candidates(@PathVariable("id") Long id,
                                             @RequestParam(value = "refresh", required = false) Boolean refresh) {
        return Result.ok(demandService.candidates(id, refresh));
    }
}
