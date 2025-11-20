package com.creative.backend.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 缓存配置属性
 * @author LiChongWei
 * @date 2025/11/20
 * @description 缓存相关配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "cache")
public class CacheProperties {

    /**
     * 是否启用缓存
     */
    private boolean enabled = true;

    /**
     * 默认过期时间（秒）
     */
    private long defaultExpire = 1800;

    /**
     * 是否缓存空值
     */
    private boolean cacheNull = false;

    /**
     * 缓存预热配置
     */
    private Warmup warmup = new Warmup();

    /**
     * 缓存监控配置
     */
    private Monitor monitor = new Monitor();

    @Data
    public static class Warmup {
        /**
         * 是否启用缓存预热
         */
        private boolean enabled = true;

        /**
         * 预热延迟时间（秒）
         */
        private int delay = 30;

        /**
         * 预热题目数量
         */
        private int problemCount = 10;

        /**
         * 预热页数
         */
        private int pageCount = 3;
    }

    @Data
    public static class Monitor {
        /**
         * 是否启用监控
         */
        private boolean enabled = true;

        /**
         * 统计信息保留时间（秒）
         */
        private long statsRetention = 3600;

        /**
         * 是否记录详细日志
         */
        private boolean detailedLog = false;
    }

    /**
     * 不同类型缓存的过期时间配置
     */
    @Data
    public static class Expire {
        /**
         * 题目列表缓存过期时间（秒）
         */
        private long problemList = 600;

        /**
         * 题目详情缓存过期时间（秒）
         */
        private long problemDetail = 1800;

        /**
         * 题目URL缓存过期时间（秒）
         */
        private long problemUrl = 3600;

        /**
         * 随机题目缓存过期时间（秒）
         */
        private long randomProblem = 300;

        /**
         * 用户相关缓存过期时间（秒）
         */
        private long user = 900;

        /**
         * 统计数据缓存过期时间（秒）
         */
        private long stats = 300;
    }

    private Expire expire = new Expire();
}