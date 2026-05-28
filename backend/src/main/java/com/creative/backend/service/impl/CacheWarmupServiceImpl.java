package com.creative.backend.service.impl;

import com.creative.backend.service.CacheWarmupService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.stream.Collectors;

/**
 * 缓存预热服务实现
 * @author LiChongWei
 * @date 2025/11/20
 * @description 系统启动时预热热点数据
 */
@Slf4j
@Service
@RequiredArgsConstructor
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
    public void run(ApplicationArguments args) throws Exception {

    }
}