package com.creative.backend.annotation;

import java.lang.annotation.*;

/**
 * 自定义缓存注解
 * @author LiChongWei
 * @date 2025/11/20
 * @description 提供更灵活的缓存控制
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Cache {

    /**
     * 缓存名称
     */
    String value() default "";

    /**
     * 缓存key，支持SpEL表达式
     */
    String key() default "";

    /**
     * 缓存过期时间（秒）
     */
    long expire() default -1;

    /**
     * 是否缓存空值
     */
    boolean cacheNull() default false;

    /**
     * 缓存条件，支持SpEL表达式
     */
    String condition() default "";

    /**
     * 排除缓存条件，支持SpEL表达式
     */
    String unless() default "";

    /**
     * 缓存策略
     */
    CacheStrategy strategy() default CacheStrategy.SIMPLE;

    /**
     * 缓存预热
     */
    boolean preload() default false;

    /**
     * 预热参数
     */
    String[] preloadParams() default {};

    /**
     * 缓存策略枚举
     */
    enum CacheStrategy {
        /**
         * 简单缓存
         */
        SIMPLE,
        
        /**
         * 多级缓存（本地+Redis）
         */
        MULTI_LEVEL,
        
        /**
         * 写穿透缓存
         */
        WRITE_THROUGH,
        
        /**
         * 写回缓存
         */
        WRITE_BACK,
        
        /**
         * 旁路缓存
         */
        CACHE_ASIDE
    }
}