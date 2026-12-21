package com.hkms.service;

import com.hkms.vo.WorkerRankVo;

import java.util.List;

/**
 * 钟点工周榜：只统计本周（周一 00:00 ~ 下周一 00:00）的数据，数据存在 Redis 的 ZSet 里。
 */
public interface LeaderboardService {

    /** 刷新某个钟点工的本周分数（从数据库统计本周完成单数 + 本周评价，写入 ZSet） */
    void refreshWorker(Long workerId);

    /** 每周一 00:00 由定时任务调用：把上周榜单存档，然后清零开始新一周 */
    void settleAndReset();

    /** 取本周前 N 名，组装昵称、头像等信息返回给前端 */
    List<WorkerRankVo> topN(int limit);
}