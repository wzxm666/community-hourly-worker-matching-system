package com.hkms.config;

import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Redisson 配置：创建 RedissonClient（分布式锁靠它创建 RLock）。
 * <p>
 * 连接地址不在代码里写死，直接读 application-dev.yml 里 spring.data.redis 的配置，
 * 和 Spring Data Redis（缓存）共用同一个 Redis。
 * 用法见 utils/DistributedLock.java。
 */
@Configuration
public class RedissonConfig {

    @Value("${spring.data.redis.host:localhost}")
    private String host;

    @Value("${spring.data.redis.port:6379}")
    private int port;

    @Value("${spring.data.redis.password:}")
    private String password;

    @Value("${spring.data.redis.database:0}")
    private int database;

    /**
     * 单机模式连接 Redis。
     * destroyMethod = "shutdown"：应用关闭时自动释放连接池，避免进程关不掉。
     */
    @Bean(destroyMethod = "shutdown")
    public RedissonClient redissonClient() {
        Config config = new Config();
        config.useSingleServer()
                .setAddress("redis://" + host + ":" + port)
                .setDatabase(database)
                .setPassword(password == null || password.isBlank() ? null : password);
        return Redisson.create(config);
    }
}