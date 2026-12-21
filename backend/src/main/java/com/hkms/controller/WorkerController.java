package com.hkms.controller;

import com.hkms.common.PageResult;
import com.hkms.common.Result;
import com.hkms.dto.PageQuery;
import com.hkms.service.LeaderboardService;
import com.hkms.service.WorkerService;
import com.hkms.vo.WorkerCardVo;
import com.hkms.vo.WorkerRankVo;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/workers")
@RequiredArgsConstructor
public class WorkerController {

    private final WorkerService workerService;
    private final LeaderboardService leaderboardService;

    /** R02 平台钟点工列表（公开） */
    @GetMapping
    public Result<PageResult<WorkerCardVo>> getWorkerList(PageQuery query) {
        return Result.ok(workerService.getWorkerListByPage(query));
    }

    /** R03 钟点工口碑周榜（公开）：只算本周数据，从 Redis ZSet 取前 limit 名，默认 10，最大 50 */
    @GetMapping("/ranking")
    public Result<List<WorkerRankVo>> ranking(@RequestParam(defaultValue = "10") Integer limit) {
        int n = Math.min(Math.max(limit == null ? 10 : limit, 1), 50);
        return Result.ok(leaderboardService.topN(n));
    }
}
