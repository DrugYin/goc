package com.creative.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.creative.backend.config.CacheProperties;
import com.creative.backend.controller.problem.param.QueryProblemsParam;
import com.creative.backend.controller.problem.vo.ProblemUrlVO;
import com.creative.backend.controller.problem.vo.ProblemVO;
import com.creative.backend.domain.SysProblem;
import com.creative.backend.pojo.PageResult;
import com.creative.backend.service.CacheService;
import com.creative.backend.service.CacheWarmupService;
import com.creative.backend.service.SysProblemService;
import com.creative.backend.mapper.SysProblemMapper;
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

    private final CacheService cacheService;
    private final SysProblemService sysProblemService;
    private final SysProblemMapper sysProblemMapper;
    private final ThreadPoolExecutor cacheWarmupExecutor;
    private final CacheProperties cacheProperties;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (cacheProperties.isEnabled() && cacheProperties.getWarmup().isEnabled()) {
            log.info("缓存预热已启用，延迟 {} 秒后开始执行...", cacheProperties.getWarmup().getDelay());
            
            // 延迟执行预热，避免影响应用启动
            CompletableFuture.runAsync(() -> {
                try {
                    Thread.sleep(cacheProperties.getWarmup().getDelay() * 1000L);
                    warmupAll();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    log.warn("缓存预热被中断");
                } catch (Exception e) {
                    log.error("缓存预热执行失败", e);
                }
            }, cacheWarmupExecutor);
        } else {
            log.info("缓存预热已禁用");
        }
    }

    @Override
    public void warmupAll() {
        try {
            log.info("开始预热所有缓存");
            
            // 并行预热不同类型的缓存
            CompletableFuture<Void> problemsFuture = CompletableFuture.runAsync(this::warmupProblems, cacheWarmupExecutor);
            CompletableFuture<Void> hotProblemsFuture = CompletableFuture.runAsync(this::warmupHotProblems, cacheWarmupExecutor);
            
            // 等待所有预热完成
            CompletableFuture.allOf(problemsFuture, hotProblemsFuture).join();
            
            log.info("所有缓存预热完成");
        } catch (Exception e) {
            log.error("缓存预热失败", e);
        }
    }

    @Override
    public void warmupProblems() {
        try {
            log.info("开始预热题目列表缓存");
            
            // 预热前几页的题目列表
            int pageCount = cacheProperties.getWarmup().getPageCount();
            for (int page = 1; page <= pageCount; page++) {
                for (int pageSize = 10; pageSize <= 20; pageSize += 10) {
                    QueryProblemsParam param = new QueryProblemsParam();
                    param.setPage(page);
                    param.setPageSize(pageSize);
                    
                    // 预热不同难度的题目列表
                    warmupProblemsByDifficulty(param, null);
                    warmupProblemsByDifficulty(param, List.of(1));
                    warmupProblemsByDifficulty(param, List.of(2));
                    warmupProblemsByDifficulty(param, List.of(3));
                }
            }
            
            log.info("题目列表缓存预热完成");
        } catch (Exception e) {
            log.error("题目列表缓存预热失败", e);
        }
    }

    private void warmupProblemsByDifficulty(QueryProblemsParam param, List<Integer> difficulties) {
        try {
            param.setDifficulties(difficulties);
            PageResult<ProblemVO> result = sysProblemService.getProblemList(param);
            log.debug("预热题目列表: page={}, size={}, difficulties={}, count={}", 
                    param.getPage(), param.getPageSize(), difficulties, result.getTotal());
        } catch (Exception e) {
            log.error("预热题目列表失败: page={}, size={}, difficulties={}", 
                    param.getPage(), param.getPageSize(), difficulties, e);
        }
    }

    @Override
    public void warmupHotProblems() {
        try {
            log.info("开始预热热门题目缓存");
            
            // 获取前N个题目作为热门题目
            int problemCount = cacheProperties.getWarmup().getProblemCount();
            Page<SysProblem> page = sysProblemMapper.selectPage(
                    new Page<>(1, problemCount),
                    new LambdaQueryWrapper<SysProblem>()
                            .orderByAsc(SysProblem::getCustomId)
            );
            
            List<CompletableFuture<Void>> futures = new ArrayList<>();
            for (SysProblem problem : page.getRecords()) {
                futures.add(CompletableFuture.runAsync(() -> {
                    try {
                        // 预热题目URL
                        String cacheKey = "problem::url:" + problem.getId();
                        cacheService.set(cacheKey, new ProblemUrlVO(problem.getUrl()), 3600);
                        log.debug("预热题目URL: id={}, customId={}", problem.getId(), problem.getCustomId());
                    } catch (Exception e) {
                        log.error("预热题目URL失败: id={}", problem.getId(), e);
                    }
                }, cacheWarmupExecutor));
            }
            
            // 等待所有热门题目预热完成
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
            
            log.info("热门题目缓存预热完成");
        } catch (Exception e) {
            log.error("热门题目缓存预热失败", e);
        }
    }



    @Override
    public void warmupUsers() {
        // 预热用户相关缓存（根据业务需求实现）
        log.info("用户缓存预热暂未实现");
    }
}