package com.hkms.controller;

import com.hkms.common.Result;
import com.hkms.dto.ReviewCreateDto;
import com.hkms.service.ReviewService;
import com.hkms.vo.ReviewCreateVo;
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
 * R15 订单评价
 */
@Tag(name = "评价")
@RestController
@RequestMapping("/reviews")
@RequiredArgsConstructor
@PreAuthorize("hasRole('RESIDENT')")
public class ReviewController {

    private final ReviewService reviewService;

    @Operation(summary = "R15 提交评价")
    @PostMapping
    public Result<ReviewCreateVo> create(@RequestBody @Valid ReviewCreateDto dto) {
        return Result.ok(reviewService.create(dto));
    }
}
