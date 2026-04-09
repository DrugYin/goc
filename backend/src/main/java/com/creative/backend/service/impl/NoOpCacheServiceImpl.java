package com.creative.backend.service.impl;

import com.creative.backend.service.CacheService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * 缓存关闭时的空实现，避免应用因为 Redis 未配置而启动失败。
 */
@Slf4j
@Service
@ConditionalOnProperty(prefix = "cache", name = "enabled", havingValue = "false")
public class NoOpCacheServiceImpl implements CacheService {

    @Override
    public <T> T get(String key, Class<T> clazz) {
        return null;
    }

    @Override
    public void set(String key, Object value) {
        log.debug("缓存已关闭，忽略 set 操作, key: {}", key);
    }

    @Override
    public void set(String key, Object value, long timeout) {
        log.debug("缓存已关闭，忽略 set(timeout) 操作, key: {}", key);
    }

    @Override
    public void delete(String key) {
        log.debug("缓存已关闭，忽略 delete 操作, key: {}", key);
    }

    @Override
    public void delete(Collection<String> keys) {
        log.debug("缓存已关闭，忽略批量 delete 操作, count: {}", keys == null ? 0 : keys.size());
    }

    @Override
    public void deleteByPattern(String pattern) {
        log.debug("缓存已关闭，忽略按模式删除操作, pattern: {}", pattern);
    }

    @Override
    public boolean exists(String key) {
        return false;
    }

    @Override
    public boolean expire(String key, long timeout) {
        return false;
    }

    @Override
    public long getExpire(String key) {
        return -1;
    }

    @Override
    public Map<String, Object> multiGet(Collection<String> keys) {
        return Collections.emptyMap();
    }

    @Override
    public void multiSet(Map<String, Object> map) {
        log.debug("缓存已关闭，忽略 multiSet 操作, count: {}", map == null ? 0 : map.size());
    }

    @Override
    public void preload(String... keys) {
        log.debug("缓存已关闭，忽略 preload 操作");
    }

    @Override
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("enabled", false);
        stats.put("mode", "noop");
        stats.put("hitCount", 0);
        stats.put("missCount", 0);
        stats.put("setCount", 0);
        stats.put("deleteCount", 0);
        stats.put("totalCount", 0);
        stats.put("hitRate", 0.0);
        return stats;
    }

    @Override
    public void clear() {
        log.debug("缓存已关闭，忽略 clear 操作");
    }

    @Override
    public Set<String> keys(String pattern) {
        return Collections.emptySet();
    }
}
