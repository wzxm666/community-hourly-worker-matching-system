package com.hkms.service;

import com.hkms.vo.WorkerRankVo;

import java.util.List;

/**
 * 钟点工排行榜：数据存在 Redis 的 ZSet（有序集合）里。
 */
public interface LeaderboardService {

    /** 刷新某个钟点工的排名分数（从数据库读最新评分/完成单数，写入 ZSet） */
    void refreshWorker(Long workerId);

    /** 清空并按数据库重建整个排行榜（缓存为空或启动兜底时用） */
    void rebuildAll();

    /** 取前 N 名，组装昵称、头像等信息返回给前端 */
    List<WorkerRankVo> topN(int limit);
}