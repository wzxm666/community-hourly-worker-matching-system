package com.hkms.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 业务参数绑定（application.yml 中 hk.* 节点），启动时校验缺失即报错，避免硬编码。
 */
@Data
@Component
@ConfigurationProperties(prefix = "hk")
public class HkProperties {

    private Match match = new Match();
    private Order order = new Order();
    private Worker worker = new Worker();
    private Token token = new Token();
    private File file = new File();
    private TencentMap tencentMap = new TencentMap();
    private Jwt jwt = new Jwt();

    @Data
    public static class Match {
        /** 评价维度权重（%） */
        private Integer weightReview = 40;
        /** 完成率维度权重（%） */
        private Integer weightFinish = 25;
        /** 响应速度维度权重（%） */
        private Integer weightResponse = 20;
        /** 价格匹配度权重（%） */
        private Integer weightPrice = 15;
        /** 候选数量上限 */
        private Integer topN = 10;
        /** 需求可选服务项目上限 */
        private Integer maxSkillCount = 5;
    }

    @Data
    public static class Order {
        /** 平台抽成比例（模拟） */
        private Double platformRate = 0.10;
        /** 需求接单超时分钟数 */
        private Integer demandTimeoutMinutes = 120;
        /** 待支付订单自动取消分钟数 */
        private Integer autoCancelUnpaidMinutes = 30;
    }

    @Data
    public static class Worker {
        /** 默认服务半径（米） */
        private Integer defaultRadius = 3000;
        /** 健康证到期提醒天数 */
        private Integer healthCertRemindDays = 30;
    }

    @Data
    public static class Token {
        private String header = "Authorization";
        private String prefix = "Bearer ";
    }

    @Data
    public static class File {
        /** 上传根目录 */
        private String uploadPath = "D:/housekeeping/upload/";
        /** 对外访问前缀 */
        private String accessPrefix = "/upload/";
        /** 允许扩展名，逗号分隔 */
        private String allowedExt = "jpg,jpeg,png,webp";
    }

    @Data
    public static class TencentMap {
        /** 腾讯位置服务 Key（地址转经纬度用） */
        private String key = "";
    }

    @Data
    public static class Jwt {
        /** HMAC 密钥，至少 32 字节 */
        private String secret;
        /** 令牌有效期（秒） */
        private Long expireSeconds = 7200L;
        /** 刷新令牌有效期（秒） */
        private Long refreshSeconds = 604800L;
    }
}
