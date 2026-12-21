package com.hkms.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hkms.entity.Review;
import com.hkms.entity.ServiceOrder;
import com.hkms.entity.SysUser;
import com.hkms.entity.WorkerProfile;
import com.hkms.mapper.ReviewMapper;
import com.hkms.mapper.ServiceOrderMapper;
import com.hkms.mapper.SysUserMapper;
import com.hkms.mapper.WorkerProfileMapper;
import com.hkms.service.LeaderboardService;
import com.hkms.vo.WorkerRankVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 钟点工周榜实现：用 Redis 的 ZSet 存"钟点工 ID → 本周得分"。
 * <p>
 * 周榜规则（只算本周，周一切换）：
 * 1. 本周范围 = 本周一 00:00 到 下周一 00:00；
 * 2. 本周得分 = 本周评价平均分 × 20（本周没评价算 0 分）+ 本周完成订单数；
 * 3. 每周一 00:00 定时任务把上周榜存档到 hk:rank:worker:last，然后清零开始新一周；
 * 4. Redis 里记录榜单属于哪一周（tag = 周一日期），查询时发现不是本周会自动重建，防止周一停机漏了结算。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LeaderboardServiceImpl implements LeaderboardService {

    /** 本周榜 ZSet */
    public static final String RANK_KEY = "hk:rank:worker:week";
    /** 本周榜属于哪一周（值是周一日期，如 2026-12-21） */
    public static final String RANK_TAG_KEY = "hk:rank:worker:week:tag";
    /** 上周结算存档 ZSet */
    public static final String LAST_RANK_KEY = "hk:rank:worker:last";
    /** 上周存档属于哪一周 */
    public static final String LAST_TAG_KEY = "hk:rank:worker:last:tag";

    private final StringRedisTemplate redisTemplate;
    private final WorkerProfileMapper workerProfileMapper;
    private final SysUserMapper sysUserMapper;
    private final ServiceOrderMapper orderMapper;
    private final ReviewMapper reviewMapper;

    @Override
    public void refreshWorker(Long workerId) {
        // 如果 Redis 里的榜单还是上周的，先按本周重建一次
        ensureCurrentWeek();

        WorkerProfile worker = workerProfileMapper.selectById(workerId);
        // 不存在或未过审的钟点工不进排行榜，顺手从 ZSet 里删掉
        if (worker == null || !Integer.valueOf(1).equals(worker.getAuditStatus())) {
            redisTemplate.opsForZSet().remove(RANK_KEY, String.valueOf(workerId));
            return;
        }
        // ZADD：member 用钟点工 ID，score 用本周得分（分数变了会直接覆盖）
        redisTemplate.opsForZSet().add(RANK_KEY, String.valueOf(workerId), calcWeekScore(workerId).score);
    }

    @Override
    public void settleAndReset() {
        LocalDate thisMonday = currentMonday();
        LocalDate lastMonday = thisMonday.minusWeeks(1);
        String tag = redisTemplate.opsForValue().get(RANK_TAG_KEY);

        // 1. 结算：如果当前榜单确实是上一周的，先把它存档到 last
        if (lastMonday.toString().equals(tag)) {
            Set<ZSetOperations.TypedTuple<String>> oldTuples =
                    redisTemplate.opsForZSet().rangeWithScores(RANK_KEY, 0, -1);
            redisTemplate.delete(LAST_RANK_KEY);
            if (oldTuples != null) {
                for (ZSetOperations.TypedTuple<String> t : oldTuples) {
                    redisTemplate.opsForZSet().add(LAST_RANK_KEY, t.getValue(), t.getScore());
                }
            }
            redisTemplate.opsForValue().set(LAST_TAG_KEY, tag);
            log.info("周榜结算完成：已存档上周榜单 tag={}，共 {} 人", tag, oldTuples == null ? 0 : oldTuples.size());
        }

        // 2. 清零并重建本周榜单
        rebuildCurrentWeek();
        log.info("周榜已重置，开启新一周统计 tag={}", thisMonday);
    }

    @Override
    public List<WorkerRankVo> topN(int limit) {
        ensureCurrentWeek();

        // 按分数从高到低取前 limit 名：每个元素 = 成员值(钟点工ID) + 分数
        Set<ZSetOperations.TypedTuple<String>> tuples =
                redisTemplate.opsForZSet().reverseRangeWithScores(RANK_KEY, 0, limit - 1);
        if (tuples == null || tuples.isEmpty()) {
            return List.of();
        }

        // 两段式批量查：先收集 ID，再一次 IN 查询把档案和账号查回来，避免 N+1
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
            WeekScore ws = calcWeekScore(workerId);
            WorkerRankVo vo = new WorkerRankVo();
            vo.setRank(rank++);
            vo.setWorkerId(workerId);
            vo.setWeekRatingAvg(ws.ratingAvg);
            vo.setWeekOrderCount(ws.orderCount);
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

    // ================== 私有方法 ==================

    /** 本周一是几号（周一算一周的开始，周日也归到本周） */
    private LocalDate currentMonday() {
        return LocalDate.now().with(DayOfWeek.MONDAY);
    }

    /** 如果 Redis 里的榜单不是本周的（比如周一 0 点服务没开），自动重建一次 */
    private void ensureCurrentWeek() {
        String tag = redisTemplate.opsForValue().get(RANK_TAG_KEY);
        if (!currentMonday().toString().equals(tag)) {
            rebuildCurrentWeek();
        }
    }

    /** 删掉旧榜单，按数据库重新统计所有审核通过的钟点工本周得分 */
    private void rebuildCurrentWeek() {
        LocalDate monday = currentMonday();
        redisTemplate.delete(RANK_KEY);
        List<WorkerProfile> workers = workerProfileMapper.selectList(
                Wrappers.<WorkerProfile>lambdaQuery().eq(WorkerProfile::getAuditStatus, 1));
        for (WorkerProfile worker : workers) {
            redisTemplate.opsForZSet().add(RANK_KEY, String.valueOf(worker.getId()),
                    calcWeekScore(worker.getId()).score);
        }
        redisTemplate.opsForValue().set(RANK_TAG_KEY, monday.toString());
    }

    /** 本周得分 = 本周评价平均分 × 20 + 本周完成订单数 */
    private WeekScore calcWeekScore(Long workerId) {
        LocalDateTime weekStart = currentMonday().atStartOfDay();
        LocalDateTime weekEnd = weekStart.plusDays(7);

        // 1. 本周评价：review.created_at 落在 [周一, 下周一)
        List<Review> reviews = reviewMapper.selectList(Wrappers.<Review>lambdaQuery()
                .eq(Review::getWorkerId, workerId)
                .ge(Review::getCreatedAt, weekStart)
                .lt(Review::getCreatedAt, weekEnd));
        BigDecimal ratingAvg = BigDecimal.ZERO;
        if (!reviews.isEmpty()) {
            int sum = reviews.stream().mapToInt(r -> r.getScore() == null ? 0 : r.getScore()).sum();
            ratingAvg = BigDecimal.valueOf(sum)
                    .divide(BigDecimal.valueOf(reviews.size()), 2, RoundingMode.HALF_UP);
        }

        // 2. 本周完成订单数：order_status=4 且 finish_time 落在本周
        Long finished = orderMapper.selectCount(Wrappers.<ServiceOrder>lambdaQuery()
                .eq(ServiceOrder::getWorkerId, workerId)
                .eq(ServiceOrder::getOrderStatus, 4)
                .ge(ServiceOrder::getFinishTime, weekStart)
                .lt(ServiceOrder::getFinishTime, weekEnd));
        int orderCount = finished == null ? 0 : finished.intValue();

        // 3. 综合得分，保留两位小数
        double score = ratingAvg.multiply(BigDecimal.valueOf(20)).add(BigDecimal.valueOf(orderCount))
                .setScale(2, RoundingMode.HALF_UP).doubleValue();
        return new WeekScore(ratingAvg, orderCount, score);
    }

    /** 一个小结果对象：本周评价均分、本周完成单数、综合得分 */
    private record WeekScore(BigDecimal ratingAvg, int orderCount, double score) {
    }
}