package com.hkms.controller;

import com.hkms.common.PageResult;
import com.hkms.common.Result;
import com.hkms.dto.AuditQueryDto;
import com.hkms.dto.WorkerAuditDto;
import com.hkms.service.AdminService;
import com.hkms.vo.AuditItemVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * M 组：管理端接口
 * <p>
 * 只有管理员角色能进；普通用户调会拿到 40300。
 * 本轮实现的是资质审核这条线，其他管理功能（用户管理、订单调度等）暂未实现。
 */
@Tag(name = "管理端")
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    /** M01 资质审核列表：?auditStatus=0 只看待审核 */
    @Operation(summary = "M01 资质审核列表")
    @GetMapping("/workers/audits")
    public Result<PageResult<AuditItemVo>> audits(AuditQueryDto query) {
        return Result.ok(adminService.auditPage(query));
    }

    /** M02 审核：auditStatus=1 通过，=2 驳回（必须填原因） */
    @Operation(summary = "M02 资质审核")
    @PutMapping("/workers/{id}/audit")
    public Result<Map<String, Object>> audit(@PathVariable("id") Long id,
                                            @RequestBody @Valid WorkerAuditDto dto) {
        return Result.ok(adminService.audit(id, dto));
    }
}
