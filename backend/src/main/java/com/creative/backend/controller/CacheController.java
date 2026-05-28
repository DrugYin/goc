package com.creative.backend.controller;

import com.creative.backend.pojo.ResponseResult;
import com.creative.backend.config.CacheProperties;
import com.creative.backend.service.CacheService;
import com.creative.backend.service.CacheWarmupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * 缓存管理控制器
 * @author LiChongWei
 * @date 2025/11/20
 * @description 提供缓存管理和监控接口
 */
@Slf4j
@RestController
@RequestMapping("/cache")
@RequiredArgsConstructor
@Tag(name = "缓存管理", description = "缓存管理和监控相关接口")
public class CacheController {

    private final CacheProperties cacheProperties;
    private final CacheService cacheService;
    private final CacheWarmupService cacheWarmupService;

    /**
     * 获取缓存统计信息
     */
    @GetMapping("/stats")
    @Operation(summary = "获取缓存统计信息", description = "获取缓存命中率等统计信息")
    public ResponseResult<Map<String, Object>> getCacheStats() {
        Map<String, Object> stats = cacheService.getStats();
        return ResponseResult.success(stats);
    }

    /**
     * 清除指定缓存
     */
    @DeleteMapping("/key/{key}")
    @Operation(summary = "清除指定缓存", description = "根据key清除指定缓存")
    public ResponseResult<Void> deleteCache(@PathVariable String key) {
        cacheService.delete(key);
        return ResponseResult.success();
    }

    /**
     * 按模式清除缓存
     */
    @DeleteMapping("/pattern")
    @Operation(summary = "按模式清除缓存", description = "根据模式批量清除缓存")
    public ResponseResult<Void> deleteCacheByPattern(@RequestParam String pattern) {
        cacheService.deleteByPattern(pattern);
        return ResponseResult.success();
    }

    /**
     * 清除所有缓存
     */
    @DeleteMapping("/all")
    @Operation(summary = "清除所有缓存", description = "清除系统中的所有缓存")
    public ResponseResult<Void> clearAllCache() {
        cacheService.clear();
        return ResponseResult.success();
    }

    /**
     * 获取缓存keys
     */
    @GetMapping("/keys")
    @Operation(summary = "获取缓存keys", description = "根据模式获取匹配的缓存keys")
    public ResponseResult<Set<String>> getCacheKeys(@RequestParam(required = false, defaultValue = "*") String pattern) {
        Set<String> keys = cacheService.keys(pattern);
        return ResponseResult.success(keys);
    }

    /**
     * 获取缓存内容
     */
    @GetMapping("/key/{key}")
    @Operation(summary = "获取缓存内容", description = "根据key获取缓存内容")
    public ResponseResult<Object> getCacheValue(@PathVariable String key) {
        Object value = cacheService.get(key, Object.class);
        return ResponseResult.success(value);
    }

    /**
     * 设置缓存
     */
    @PostMapping("/key/{key}")
    @Operation(summary = "设置缓存", description = "手动设置缓存内容")
    public ResponseResult<Void> setCache(
            @PathVariable String key,
            @RequestBody Map<String, Object> request) {
        Object value = request.get("value");
        Long expire = (Long) request.get("expire");
        
        if (expire != null && expire > 0) {
            cacheService.set(key, value, expire);
        } else {
            cacheService.set(key, value);
        }
        
        return ResponseResult.success();
    }

    /**
     * 检查缓存是否存在
     */
    @GetMapping("/exists/{key}")
    @Operation(summary = "检查缓存是否存在", description = "检查指定key的缓存是否存在")
    public ResponseResult<Boolean> cacheExists(@PathVariable String key) {
        boolean exists = cacheService.exists(key);
        return ResponseResult.success(exists);
    }

    /**
     * 获取缓存过期时间
     */
    @GetMapping("/expire/{key}")
    @Operation(summary = "获取缓存过期时间", description = "获取指定key的缓存过期时间")
    public ResponseResult<Long> getCacheExpire(@PathVariable String key) {
        long expire = cacheService.getExpire(key);
        return ResponseResult.success(expire);
    }

    /**
     * 设置缓存过期时间
     */
    @PutMapping("/expire/{key}")
    @Operation(summary = "设置缓存过期时间", description = "设置指定key的缓存过期时间")
    public ResponseResult<Boolean> setCacheExpire(
            @PathVariable String key,
            @RequestParam long expire) {
        boolean result = cacheService.expire(key, expire);
        return ResponseResult.success(result);
    }

    /**
     * 缓存预热
     */
    @PostMapping("/warmup")
    @Operation(summary = "缓存预热", description = "执行缓存预热操作")
    public ResponseResult<Map<String, Object>> warmupCache(
            @RequestParam(required = false, defaultValue = "all") String type) {
        
        Map<String, Object> result = new HashMap<>();
        long startTime = System.currentTimeMillis();
        
        try {
            switch (type.toLowerCase()) {
                case "problems":
                    cacheWarmupService.warmupProblems();
                    result.put("message", "题目缓存预热完成");
                    break;
                case "hot":
                    cacheWarmupService.warmupHotProblems();
                    result.put("message", "热门题目缓存预热完成");
                    break;
                case "users":
                    cacheWarmupService.warmupUsers();
                    result.put("message", "用户缓存预热完成");
                    break;
                case "all":
                default:
                    cacheWarmupService.warmupAll();
                    result.put("message", "所有缓存预热完成");
                    break;
            }
            
            long endTime = System.currentTimeMillis();
            result.put("cost", endTime - startTime);
            result.put("success", true);
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
            log.error("缓存预热失败", e);
        }
        
        return ResponseResult.success(result);
    }

    /**
     * 获取缓存健康状态
     */
    @GetMapping("/health")
    @Operation(summary = "获取缓存健康状态", description = "检查缓存系统的健康状态")
    public ResponseResult<Map<String, Object>> getCacheHealth() {
        Map<String, Object> health = new HashMap<>();

        if (!cacheProperties.isEnabled()) {
            health.put("status", "DISABLED");
            health.put("mode", "noop");
            health.put("timestamp", System.currentTimeMillis());
            health.put("test_passed", true);
            health.putAll(cacheService.getStats());
            return ResponseResult.success(health);
        }
        
        try {
            // 测试缓存读写
            String testKey = "health_check_" + System.currentTimeMillis();
            String testValue = "test_value";
            
            cacheService.set(testKey, testValue, 10);
            String retrievedValue = cacheService.get(testKey, String.class);
            cacheService.delete(testKey);
            
            boolean isHealthy = testValue.equals(retrievedValue);
            
            health.put("status", isHealthy ? "UP" : "DOWN");
            health.put("timestamp", System.currentTimeMillis());
            health.put("test_passed", isHealthy);
            
            // 获取统计信息
            Map<String, Object> stats = cacheService.getStats();
            health.putAll(stats);
            
        } catch (Exception e) {
            health.put("status", "DOWN");
            health.put("error", e.getMessage());
            health.put("timestamp", System.currentTimeMillis());
        }
        
        return ResponseResult.success(health);
    }
}
