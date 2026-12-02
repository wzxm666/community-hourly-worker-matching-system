package com.hkms.controller;

import com.hkms.common.PageResult;
import com.hkms.common.Result;
import com.hkms.dto.PageQuery;
import com.hkms.service.WorkerService;
import com.hkms.vo.WorkerCardVo;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/workers")
@RequiredArgsConstructor
public class WorkerController {

    private final WorkerService workerService;

    /** R02 平台钟点工列表（公开） */
    @GetMapping
    public Result<PageResult<WorkerCardVo>> getWorkerList(PageQuery query) {
        return Result.ok(workerService.getWorkerListByPage(query));
    }
}
