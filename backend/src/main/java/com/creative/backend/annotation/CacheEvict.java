package com.creative.backend.annotation;

import java.lang.annotation.*;

/**
 * 缓存清除注解
 * @author LiChongWei
 * @date 2025/11/20
 * @description 清除指定缓存
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface CacheEvict {

    /**
     * 缓存名称
     */
    String value() default "";

    /**
     * 缓存key，支持SpEL表达式
     */
    String key() default "";

    /**
     * 是否清除所有缓存
     */
    boolean allEntries() default false;

    /**
     * 是否在方法执行前清除缓存
     */
    boolean beforeInvocation() default false;

    /**
     * 清除条件，支持SpEL表达式
     */
    String condition() default "";

    /**
     * 批量清除的缓存key模式
     */
    String[] patterns() default {};
}