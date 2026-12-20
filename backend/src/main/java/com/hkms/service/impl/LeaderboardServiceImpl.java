package com.hkms.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hkms.entity.SysUser;
import com.hkms.entity.WorkerProfile;
import com.hkms.mapper.SysUserMapper;
import com.hkms.mapper.WorkerProfileMapper;
import com.hkms.service.LeaderboardService;
import com.hkms.vo.WorkerRankVo;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 排行榜实现：用 Redis 的 ZSet（有序集合）存"钟点工 ID → 综合得分"。
 * <p>
 * ZSet 的好处：写入分数后 Redis 自动按分数排好序，取前 N 名只要一条 ZREVRANGE 命令，不用每次查库排序。
 * 得分规则：平均星级 × 20（满分 100）+ 完成订单数（活跃度加分，每单 +1）。
 */
@Service
@RequiredArgsConstructor
public class LeaderboardServiceImpl implements LeaderboardService {

    /** Redis 里存排行榜的 key */
    public static final String RANK_KEY = "hk:rank:worker";

    private final StringRedisTemplate redisTemplate;
    private final WorkerProfileMapper workerProfileMapper;
    private final SysUserMapper sysUserMapper;

    @Override
    public void refreshWorker(Long workerId) {
        WorkerProfile worker = workerProfileMapper.selectById(workerId);
        // 不存在或未过审的钟点工不进排行榜，顺手从 ZSet 里删掉
        if (worker == null || !Integer.valueOf(1).equals(worker.getAuditStatus())) {
            redisTemplate.opsForZSet().remove(RANK_KEY, String.valueOf(workerId));
            return;
        }
        // ZADD：member 用钟点工 ID，score 用综合得分（分数变了会直接覆盖）
        redisTemplate.opsForZSet().add(RANK_KEY, String.valueOf(workerId), calcScore(worker));
    }

    @Override
    public void rebuildAll() {
        redisTemplate.delete(RANK_KEY);
        List<WorkerProfile> workers = workerProfileMapper.selectList(
                Wrappers.<WorkerProfile>lambdaQuery().eq(WorkerProfile::getAuditStatus, 1));
        for (WorkerProfile worker : workers) {
            redisTemplate.opsForZSet().add(RANK_KEY, String.valueOf(worker.getId()), calcScore(worker));
        }
    }

    @Override
    public List<WorkerRankVo> topN(int limit) {
        // 兜底：Redis 里还没有排行榜数据（比如刚清过缓存），先从数据库全量重建一次
        Long size = redisTemplate.opsForZSet().size(RANK_KEY);
        if (size == null || size == 0) {
            rebuildAll();
        }

        // 按分数从高到低取前 limit 名：结果里每个元素 = 成员值(钟点工ID) + 分数
        Set<ZSetOperations.TypedTuple<String>> tuples =
                redisTemplate.opsForZSet().reverseRangeWithScores(RANK_KEY, 0, limit - 1);
        if (tuples == null || tuples.isEmpty()) {
            return List.of();
        }

        // 两段式批量查：先把 ID 收集起来，再一次 IN 查询把档案和账号查回来，避免 N+1
        List<Long> workerIds = tuples.stream().map(t -> Long.valueOf(t.getValue())).toList();
        Map<Long, WorkerProfile> profileMap = workerProfileMapper.selectBatchIds(workerIds).stream()
                .collect(Collectors.toMap(WorkerProfile::getId, Function.identity(), (a, b) -> a));
        List<Long> userIds = profileMap.values().stream().map(WorkerProfile::getUserId).distinct().toList();
        Map<Long, SysUser> userMap = userIds.isEmpty() ? Map.of()
                : sysUserMapper.selectBatchIds(userIds).stream()
                        .collect(Collectors.toMap(SysUser::getId, Function.identity(), (a, b) -> a));

        // 按 ZSet 已经排好的顺序组装返回
        List<WorkerRankVo> list = new ArrayList<>();
        int rank = 1;
        for (ZSetOperations.TypedTuple<String> tuple : tuples) {
            Long workerId = Long.valueOf(tuple.getValue());
            WorkerProfile p = profileMap.get(workerId);
            if (p == null) {
                continue;   // 档案被删了，跳过这一条
            }
            WorkerRankVo vo = new WorkerRankVo();
            vo.setRank(rank++);
            vo.setWorkerId(workerId);
            vo.setRatingAvg(p.getRatingAvg());
            vo.setOrderCount(p.getOrderCount() == null ? 0 : p.getOrderCount());
            vo.setScore(tuple.getScore());
            SysUser user = userMap.get(p.getUserId());
            if (user != null) {
                vo.setNickname(user.getNickname());
                vo.setAvatar(user.getAvatar());
            }
            list.add(vo);
        }
        return list;
    }

    /** 综合得分 = 平均星级 × 20 + 完成订单数 */
    private double calcScore(WorkerProfile worker) {
        double rating = worker.getRatingAvg() == null ? 0 : worker.getRatingAvg().doubleValue();
        int orderCount = worker.getOrderCount() == null ? 0 : worker.getOrderCount();
        return rating * 20 + orderCount;
    }
}