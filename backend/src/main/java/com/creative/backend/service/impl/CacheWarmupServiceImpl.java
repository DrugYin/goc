package com.creative.backend.service.impl;

import com.creative.backend.service.CacheWarmupService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@ConditionalOnProperty(prefix = "cache", name = "enabled", havingValue = "true")
public class CacheWarmupServiceImpl implements CacheWarmupService, ApplicationRunner {

    @Override
    public void warmupAll() {
    }

    @Override
    public void warmupProblems() {
    }

    @Override
    public void warmupHotProblems() {
    }

    @Override
    public void warmupUsers() {
    }

    @Override
    public void run(ApplicationArguments args) {
    }
}