package com.creative.backend.utils;

import com.creative.backend.service.CacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * 缓存清理工具
 * @author LiChongWei
 * @date 2025/11/20
 * @description 清理可能损坏的缓存数据
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CacheCleanupUtil implements CommandLineRunner {

    private final CacheService cacheService;

    @Override
    public void run(String... args) throws Exception {
        // 只在启动时清理一次，避免每次都清理
        if (args.length > 0 && "cleanup-cache".equals(args[0])) {
            log.info("开始清理损坏的缓存数据...");
            
            // 清理所有 problem 相关的缓存
            cacheService.deleteByPattern("problem::*");
            
            log.info("缓存数据清理完成");
        }
    }
    
    /**
     * 清理所有可能损坏的缓存数据
     * 这个方法可以在应用启动后手动调用
     */
    public void cleanupCorruptedCache() {
        log.info("开始清理所有可能损坏的缓存数据...");
        
        try {
            // 清理所有缓存，确保没有旧的序列化数据
            cacheService.clear();
            log.info("所有缓存数据已清理");
        } catch (Exception e) {
            log.error("清理缓存数据时发生错误", e);
        }
    }
}