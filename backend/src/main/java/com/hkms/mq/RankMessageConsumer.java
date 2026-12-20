package com.hkms.mq;

import com.hkms.service.LeaderboardService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.stream.Consumer;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.connection.stream.ReadOffset;
import org.springframework.data.redis.connection.stream.StreamOffset;
import org.springframework.data.redis.connection.stream.StreamReadOptions;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 排行榜更新消息的"消费者"。
 * <p>
 * 用 @Scheduled 每秒轮询一次 Stream：有消息就读出来 → 按 workerId 刷新排行榜 → XACK 确认消费成功。
 * 为什么不用"收到就立刻处理"的监听器：轮询写法一眼能看懂，而且崩溃重启后没确认的消息还在队列里。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RankMessageConsumer {

    private final StringRedisTemplate redisTemplate;
    private final LeaderboardService leaderboardService;

    /**
     * 启动时创建消费组（如果已存在会抛 BUSYGROUP 异常，忽略即可）。
     * Redis Stream 必须"先有消费组才能读消息"，所以放这里初始化。
     */
    @PostConstruct
    public void initGroup() {
        try {
            redisTemplate.opsForStream().createGroup(
                    RankMessageProducer.STREAM_KEY, ReadOffset.from("0"), RankMessageProducer.GROUP);
        } catch (Exception e) {
            log.debug("消费组已存在，跳过创建: {}", e.getMessage());
        }
    }

    /**
     * 每 1 秒消费一次，每次最多读 10 条。
     * fixedDelay = 1500：上一次执行完 1.5 秒后再执行下一次。
     */
    @Scheduled(fixedDelay = 1500)
    public void consume() {
        List<MapRecord<String, Object, Object>> records;
        try {
            records = redisTemplate.opsForStream().read(
                    Consumer.from(RankMessageProducer.GROUP, RankMessageProducer.CONSUMER),
                    StreamReadOptions.empty().count(10),
                    StreamOffset.create(RankMessageProducer.STREAM_KEY, ReadOffset.lastConsumed()));
        } catch (Exception e) {
            // Redis 挂了等异常只打日志，等下次调度再试，不能把定时任务线程搞崩
            log.debug("读取排行榜消息失败: {}", e.getMessage());
            return;
        }
        if (records == null || records.isEmpty()) {
            return;
        }

        for (MapRecord<String, Object, Object> record : records) {
            try {
                Object workerIdValue = record.getValue().get("workerId");
                Long workerId = Long.valueOf(String.valueOf(workerIdValue));
                // 消费者不信任消息里的分数，只拿 workerId，分数一律从数据库重新查最新的
                leaderboardService.refreshWorker(workerId);
                log.info("消费排行榜消息成功 workerId={} event={}", workerId, record.getValue().get("event"));
            } catch (Exception e) {
                log.warn("处理排行榜消息失败 id={} err={}", record.getId(), e.getMessage());
            } finally {
                // XACK：告诉 Redis 这条消息处理完了，避免下次重复消费
                redisTemplate.opsForStream().acknowledge(
                        RankMessageProducer.STREAM_KEY, RankMessageProducer.GROUP, record.getId());
            }
        }
    }
}