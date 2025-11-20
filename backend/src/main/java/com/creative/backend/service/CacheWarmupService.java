package com.creative.backend.service;

/**
 * 缓存预热服务
 * @author LiChongWei
 * @date 2025/11/20
 * @description 系统启动时预热热点数据
 */
public interface CacheWarmupService {

    /**
     * 预热所有缓存
     */
    void warmupAll();

    /**
     * 预热题目相关缓存
     */
    void warmupProblems();

    /**
     * 预热热门题目
     */
    void warmupHotProblems();

    /**
     * 预热用户相关缓存
     */
    void warmupUsers();
}