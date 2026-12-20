package com.hkms.utils;

import com.hkms.common.BizException;
import com.hkms.common.BizMessages;
import com.hkms.common.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * 分布式锁工具：用 Redisson 的 RLock 把一段"同一时间只能一个人做"的代码包起来。
 * <p>
 * 典型场景：两个钟点工同时抢同一单。
 * 原理：Redis 里放一个 key（锁名），谁先抢到 key 谁执行，执行完删掉 key，后面的人才能抢。
 * <p>
 * 为什么用 Redisson 而不是自己写 SETNX：Redisson 自带"看门狗"（执行时间超过租期会自动续期，
 * 避免业务没跑完锁就过期）和可重入，释放时会校验是不是当前线程的锁，不会误删别人的锁。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DistributedLock {

    /** Redisson 客户端，由 config/RedissonConfig 创建并注入 */
    private final RedissonClient redissonClient;

    /**
     * 加锁执行一段业务代码。
     *
     * @param lockKey      锁的名字，同一个 key 互斥（如 "hk:lock:demand:accept:101"）
     * @param waitSeconds  抢锁最多等待的秒数，等不到就报"操作人数较多"
     * @param leaseSeconds 锁的租期（秒），到期自动释放，防止程序崩了锁永远不释放
     * @param action       加锁成功后要执行的业务代码
     */
    public <T> T executeWithLock(String lockKey, long waitSeconds, long leaseSeconds, Supplier<T> action) {
        RLock lock = redissonClient.getLock(lockKey);
        boolean locked = false;
        try {
            // 尝试抢锁：抢到了返回 true；等 waitSeconds 还没抢到就返回 false
            locked = lock.tryLock(waitSeconds, leaseSeconds, TimeUnit.SECONDS);
            if (!locked) {
                log.warn("获取分布式锁失败 lockKey={}", lockKey);
                throw new BizException(ErrorCode.DEMAND_STATUS_ERROR, BizMessages.LOCK_BUSY);
            }
            // 抢到锁，执行业务代码
            return action.get();
        } catch (InterruptedException e) {
            // 线程被中断（比如服务关闭），恢复中断标记
            Thread.currentThread().interrupt();
            throw new BizException(ErrorCode.SYSTEM_ERROR, BizMessages.LOCK_BUSY);
        } finally {
            // 只有"自己抢到的锁、而且现在还是自己的锁"才释放，避免重复释放或释放别人的锁
            if (locked && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }
}