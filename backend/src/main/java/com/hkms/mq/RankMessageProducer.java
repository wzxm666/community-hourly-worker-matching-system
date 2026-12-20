package com.hkms.mq;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.connection.stream.StreamRecords;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.Map;

/**
 * 排行榜更新消息的"生产者"。
 * <p>
 * 用的消息队列是 Redis Stream（Redis 5.0 自带的队列功能），不用额外安装 RabbitMQ/RocketMQ，
 * 和缓存、分布式锁共用同一个 Redis。
 * <p>
 * 流程：订单完成 / 提交评价 → 往 Stream 里塞一条消息（workerId）→ 消费组异步收到消息 → 刷新排行榜。
 * 为什么走队列而不是直接更新排行榜：评价和完成订单是主流程，排行榜只是展示用的附属功能，
 * 发消息失败或消费慢不应该拖慢/影响主流程（解耦 + 削峰）。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RankMessageProducer {

    /** Stream 名字（可以理解成"队列名"） */
    public static final String STREAM_KEY = "hk:mq:worker-rank";
    /** 消费组名：同一组里的消费者共同消费队列，一条消息只会给组里一个人 */
    public static final String GROUP = "rank-group";
    /** 消费者名字 */
    public static final String CONSUMER = "rank-consumer-1";

    private final StringRedisTemplate redisTemplate;

    /**
     * 发一条消息到队列。消息体两个字段：workerId（谁的数据变了）、event（什么事件，方便排查）。
     * 发送失败只打日志，不抛异常——队列挂了也不能影响用户下单/评价。
     */
    public void send(Long workerId, String event) {
        try {
            MapRecord<String, String, String> record = StreamRecords
                    .string(Map.of("workerId", String.valueOf(workerId), "event", event))
                    .withStreamKey(STREAM_KEY);
            redisTemplate.opsForStream().add(record);
            log.info("已发送排行榜更新消息 workerId={} event={}", workerId, event);
        } catch (Exception e) {
            log.warn("发送排行榜更新消息失败（不影响主业务） workerId={} err={}", workerId, e.getMessage());
        }
    }

    /**
     * 事务提交后再发消息。
     * 如果直接在 @Transactional 方法里发，消息可能比事务提交还快被消费，
     * 消费者查到的还是旧数据（比如旧的评分）。所以挂到 afterCommit 上，等数据库提交完再发。
     */
    public void sendAfterCommit(Long workerId, String event) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    send(workerId, event);
                }
            });
        } else {
            send(workerId, event);
        }
    }
}