package com.creative.backend.service.impl;

import com.creative.backend.service.CacheWarmupService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@ConditionalOnProperty(prefix = "cache", name = "enabled", havingValue = "false")
public class NoOpCacheWarmupServiceImpl implements CacheWarmupService {

    @Override
    public void warmupAll() {
        log.debug("缓存已关闭，忽略 warmupAll 操作");
    }

    @Override
    public void warmupProblems() {
        log.debug("缓存已关闭，忽略 warmupProblems 操作");
    }

    @Override
    public void warmupHotProblems() {
        log.debug("缓存已关闭，忽略 warmupHotProblems 操作");
    }

    @Override
    public void warmupUsers() {
        log.debug("缓存已关闭，忽略 warmupUsers 操作");
    }
}
