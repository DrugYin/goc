package com.creative.backend.service;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

/**
 * 缓存服务接口
 * @author LiChongWei
 * @date 2025/11/20
 * @description 提供高级缓存操作
 */
public interface CacheService {

    /**
     * 获取缓存
     */
    <T> T get(String key, Class<T> clazz);

    /**
     * 设置缓存
     */
    void set(String key, Object value);

    /**
     * 设置缓存并指定过期时间
     */
    void set(String key, Object value, long timeout);

    /**
     * 删除缓存
     */
    void delete(String key);

    /**
     * 批量删除缓存
     */
    void delete(Collection<String> keys);

    /**
     * 按模式删除缓存
     */
    void deleteByPattern(String pattern);

    /**
     * 检查缓存是否存在
     */
    boolean exists(String key);

    /**
     * 设置缓存过期时间
     */
    boolean expire(String key, long timeout);

    /**
     * 获取缓存过期时间
     */
    long getExpire(String key);

    /**
     * 获取多个缓存
     */
    Map<String, Object> multiGet(Collection<String> keys);

    /**
     * 设置多个缓存
     */
    void multiSet(Map<String, Object> map);

    /**
     * 缓存预热
     */
    void preload(String... keys);

    /**
     * 获取缓存统计信息
     */
    Map<String, Object> getStats();

    /**
     * 清空所有缓存
     */
    void clear();

    /**
     * 获取所有匹配的key
     */
    Set<String> keys(String pattern);
}