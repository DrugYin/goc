package com.creative.backend.service.impl;

import com.creative.backend.service.CacheService;
import com.creative.backend.utils.RedisUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 缓存服务实现
 * @author LiChongWei
 * @date 2025/11/20
 * @description 提供高级缓存操作和统计
 */
@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "cache", name = "enabled", havingValue = "true", matchIfMissing = true)
public class CacheServiceImpl implements CacheService {

    private final RedisUtil redisUtil;
    
    // 缓存统计
    private final AtomicLong hitCount = new AtomicLong(0);
    private final AtomicLong missCount = new AtomicLong(0);
    private final AtomicLong setCount = new AtomicLong(0);
    private final AtomicLong deleteCount = new AtomicLong(0);

    @Override
    public <T> T get(String key, Class<T> clazz) {
        try {
            Object value = redisUtil.get(key);
            if (value != null) {
                hitCount.incrementAndGet();
                log.debug("缓存命中, key: {}", key);
                return clazz.cast(value);
            } else {
                missCount.incrementAndGet();
                log.debug("缓存未命中, key: {}", key);
                return null;
            }
        } catch (Exception e) {
            log.error("获取缓存失败, key: {}", key, e);
            missCount.incrementAndGet();
            return null;
        }
    }

    @Override
    public void set(String key, Object value) {
        try {
            redisUtil.set(key, value);
            setCount.incrementAndGet();
            log.debug("设置缓存成功, key: {}", key);
        } catch (Exception e) {
            log.error("设置缓存失败, key: {}", key, e);
        }
    }

    @Override
    public void set(String key, Object value, long timeout) {
        try {
            redisUtil.set(key, value, timeout);
            setCount.incrementAndGet();
            log.debug("设置缓存成功, key: {}, timeout: {}s", key, timeout);
        } catch (Exception e) {
            log.error("设置缓存失败, key: {}, timeout: {}s", key, timeout, e);
        }
    }

    @Override
    public void delete(String key) {
        try {
            redisUtil.del(key);
            deleteCount.incrementAndGet();
            log.debug("删除缓存成功, key: {}", key);
        } catch (Exception e) {
            log.error("删除缓存失败, key: {}", key, e);
        }
    }

    @Override
    public void delete(Collection<String> keys) {
        if (CollectionUtils.isEmpty(keys)) {
            return;
        }
        try {
            redisUtil.del(keys);
            deleteCount.addAndGet(keys.size());
            log.debug("批量删除缓存成功, keys: {}", keys);
        } catch (Exception e) {
            log.error("批量删除缓存失败, keys: {}", keys, e);
        }
    }

    @Override
    public void deleteByPattern(String pattern) {
        try {
            Set<String> matchedKeys = redisUtil.keys(pattern);
            if (!CollectionUtils.isEmpty(matchedKeys)) {
                redisUtil.del(matchedKeys);
                deleteCount.addAndGet(matchedKeys.size());
                log.debug("按模式删除缓存成功, pattern: {}, count: {}", pattern, matchedKeys.size());
            }
        } catch (Exception e) {
            log.error("按模式删除缓存失败, pattern: {}", pattern, e);
        }
    }

    @Override
    public boolean exists(String key) {
        try {
            return redisUtil.hasKey(key);
        } catch (Exception e) {
            log.error("检查缓存存在性失败, key: {}", key, e);
            return false;
        }
    }

    @Override
    public boolean expire(String key, long timeout) {
        try {
            return redisUtil.expire(key, timeout);
        } catch (Exception e) {
            log.error("设置缓存过期时间失败, key: {}, timeout: {}s", key, timeout, e);
            return false;
        }
    }

    @Override
    public long getExpire(String key) {
        try {
            return redisUtil.getExpire(key);
        } catch (Exception e) {
            log.error("获取缓存过期时间失败, key: {}", key, e);
            return -1;
        }
    }

    @Override
    public Map<String, Object> multiGet(Collection<String> keys) {
        if (CollectionUtils.isEmpty(keys)) {
            return new HashMap<>();
        }
        
        Map<String, Object> result = new HashMap<>();
        try {
            for (String key : keys) {
                Object value = redisUtil.get(key);
                if (value != null) {
                    result.put(key, value);
                    hitCount.incrementAndGet();
                } else {
                    missCount.incrementAndGet();
                }
            }
            log.debug("批量获取缓存成功, keys: {}, hit: {}", keys, result.size());
        } catch (Exception e) {
            log.error("批量获取缓存失败, keys: {}", keys, e);
        }
        return result;
    }

    @Override
    public void multiSet(Map<String, Object> map) {
        if (CollectionUtils.isEmpty(map)) {
            return;
        }
        
        try {
            for (Map.Entry<String, Object> entry : map.entrySet()) {
                redisUtil.set(entry.getKey(), entry.getValue());
            }
            setCount.addAndGet(map.size());
            log.debug("批量设置缓存成功, count: {}", map.size());
        } catch (Exception e) {
            log.error("批量设置缓存失败", e);
        }
    }

    @Override
    public void preload(String... keys) {
        log.info("开始缓存预热, keys: {}", Arrays.toString(keys));
        // 这里可以根据业务需求实现具体的预热逻辑
        // 例如：从数据库加载热点数据到缓存
    }

    @Override
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        long hits = hitCount.get();
        long misses = missCount.get();
        long total = hits + misses;
        
        stats.put("hitCount", hits);
        stats.put("missCount", misses);
        stats.put("setCount", setCount.get());
        stats.put("deleteCount", deleteCount.get());
        stats.put("totalCount", total);
        
        if (total > 0) {
            stats.put("hitRate", (double) hits / total);
        } else {
            stats.put("hitRate", 0.0);
        }
        
        return stats;
    }

    @Override
    public void clear() {
        try {
            // 清除所有缓存（谨慎使用）
            redisUtil.del(redisUtil.keys("*"));
            log.warn("已清空所有缓存");
        } catch (Exception e) {
            log.error("清空缓存失败", e);
        }
    }

    @Override
    public Set<String> keys(String pattern) {
        try {
            return redisUtil.keys(pattern);
        } catch (Exception e) {
            log.error("获取缓存keys失败, pattern: {}", pattern, e);
            return new HashSet<>();
        }
    }
}
