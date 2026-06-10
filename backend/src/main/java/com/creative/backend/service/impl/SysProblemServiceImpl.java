package com.creative.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.creative.backend.annotation.Cache;
import com.creative.backend.controller.problem.vo.DailyProblemVO;
import com.creative.backend.controller.problem.param.QueryProblemsParam;
import com.creative.backend.controller.problem.vo.ProblemUrlVO;
import com.creative.backend.controller.problem.vo.ProblemVO;
import com.creative.backend.domain.SysDailyProblem;
import com.creative.backend.domain.SysProblem;
import com.creative.backend.exception.BusinessException;
import com.creative.backend.exception.enums.GlobalErrorCodeEnum;
import com.creative.backend.mapper.SysDailyProblemMapper;
import com.creative.backend.mapper.SysProblemMapper;
import com.creative.backend.pojo.PageResult;
import com.creative.backend.service.SysProblemService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Primary
@Service
@RequiredArgsConstructor
@Slf4j(topic = "SysProblemServiceImpl")
public class SysProblemServiceImpl extends ServiceImpl<SysProblemMapper, SysProblem>
        implements SysProblemService {

    private static final int ENABLED_STATUS = 1;
    private final SysDailyProblemMapper dailyProblemMapper;

    @Override
    @Cache(value = "problem::list", key = "#param.difficulties + ':' + #param.page + ':' + #param.pageSize + ':' + #param.searchStr", expire = 600)
    public PageResult<ProblemVO> getProblemList(QueryProblemsParam param) {
        List<Integer> difficultyValues = param.getDifficulties();
        if (difficultyValues != null && !difficultyValues.isEmpty()) {
            difficultyValues = difficultyValues.stream().sorted().toList();
            param.setDifficulties(difficultyValues);
        }
        final List<Integer> sortedDifficulties = difficultyValues;
        String searchStr = StringUtils.hasText(param.getSearchStr()) ? param.getSearchStr().trim() : null;

        LambdaQueryWrapper<SysProblem> wrapper = new LambdaQueryWrapper<SysProblem>()
                .eq(SysProblem::getStatus, ENABLED_STATUS)
                .and(StringUtils.hasText(searchStr), item -> item
                        .like(SysProblem::getTitle, searchStr)
                        .or()
                        .like(SysProblem::getCustomId, searchStr))
                .and(sortedDifficulties != null && !sortedDifficulties.isEmpty(),
                        item -> item.in(SysProblem::getDifficulty, sortedDifficulties))
                .orderByAsc(SysProblem::getCustomId);

        Page<SysProblem> page = page(new Page<>(param.getPage(), param.getPageSize()), wrapper);
        List<ProblemVO> problems = page.getRecords().stream()
                .map(item -> new ProblemVO(
                        item.getId(),
                        item.getCustomId(),
                        item.getTitle(),
                        item.getUrl(),
                        item.getDifficulty()))
                .toList();

        return new PageResult<>(page.getTotal(), problems);
    }

    @Override
    @Cache(value = "problem::url", key = "#id", expire = 3600)
    public ProblemUrlVO getProblemUrl(Long id) {
        SysProblem problem = getOne(new LambdaQueryWrapper<SysProblem>()
                .eq(SysProblem::getId, id)
                .eq(SysProblem::getStatus, ENABLED_STATUS)
                .last("LIMIT 1"));
        BusinessException.throwIfNull(problem, GlobalErrorCodeEnum.PROBLEM_NOT_FOUND);
        return new ProblemUrlVO(problem.getId(), problem.getUrl());
    }

    @Override
    public ProblemUrlVO getRandomProblem() {
        Long total = getBaseMapper().selectCount(new LambdaQueryWrapper<SysProblem>()
                .eq(SysProblem::getStatus, ENABLED_STATUS));
        BusinessException.throwIf(total == null || total == 0, GlobalErrorCodeEnum.PROBLEM_NOT_FOUND);

        long offset = ThreadLocalRandom.current().nextLong(total);
        Page<SysProblem> page = getBaseMapper().selectPage(
                new Page<>(offset + 1, 1),
                new LambdaQueryWrapper<SysProblem>()
                        .eq(SysProblem::getStatus, ENABLED_STATUS)
                        .orderByAsc(SysProblem::getId));

        BusinessException.throwIf(page.getRecords().isEmpty(), GlobalErrorCodeEnum.PROBLEM_NOT_FOUND);
        SysProblem problem = page.getRecords().getFirst();
        return new ProblemUrlVO(problem.getId(), problem.getUrl());
    }

    @Override
    public DailyProblemVO getDailyProblem() {
        LocalDate today = LocalDate.now();
        SysProblem problem = resolveDailyProblem(today);
        return new DailyProblemVO(today, problem.getId(), problem.getCustomId(), problem.getTitle(), problem.getDifficulty());
    }

    private SysProblem resolveDailyProblem(LocalDate date) {
        SysDailyProblem dailyProblem = selectDailyProblem(date);
        if (dailyProblem != null) {
            SysProblem problem = selectEnabledProblem(dailyProblem.getProblemId());
            if (problem != null) {
                return problem;
            }
            dailyProblemMapper.deleteById(dailyProblem.getId());
        }

        SysProblem selectedProblem = selectProblemForDate(date);
        SysDailyProblem newDailyProblem = new SysDailyProblem();
        newDailyProblem.setDailyDate(date);
        newDailyProblem.setProblemId(selectedProblem.getId());
        newDailyProblem.setGmtCreate(LocalDateTime.now());
        try {
            dailyProblemMapper.insert(newDailyProblem);
            return selectedProblem;
        } catch (DuplicateKeyException ex) {
            SysDailyProblem existing = selectDailyProblem(date);
            if (existing != null) {
                SysProblem existingProblem = selectEnabledProblem(existing.getProblemId());
                if (existingProblem != null) {
                    return existingProblem;
                }
            }
            BusinessException.throwException(GlobalErrorCodeEnum.PROBLEM_NOT_FOUND);
            return null;
        }
    }

    private SysDailyProblem selectDailyProblem(LocalDate date) {
        return dailyProblemMapper.selectOne(new LambdaQueryWrapper<SysDailyProblem>()
                .eq(SysDailyProblem::getDailyDate, date)
                .last("LIMIT 1"));
    }

    private SysProblem selectEnabledProblem(Long problemId) {
        return getOne(new LambdaQueryWrapper<SysProblem>()
                .eq(SysProblem::getId, problemId)
                .eq(SysProblem::getStatus, ENABLED_STATUS)
                .last("LIMIT 1"));
    }

    private SysProblem selectProblemForDate(LocalDate date) {
        Long total = getBaseMapper().selectCount(new LambdaQueryWrapper<SysProblem>()
                .eq(SysProblem::getStatus, ENABLED_STATUS));
        BusinessException.throwIf(total == null || total == 0, GlobalErrorCodeEnum.PROBLEM_NOT_FOUND);

        // LCG deterministic seed so the same date always picks the same problem
        long seed = date.toEpochDay() * 1103515245L + 12345L;
        long offset = Math.floorMod(seed, total);
        Page<SysProblem> page = getBaseMapper().selectPage(
                new Page<>(offset + 1, 1),
                new LambdaQueryWrapper<SysProblem>()
                        .eq(SysProblem::getStatus, ENABLED_STATUS)
                        .orderByAsc(SysProblem::getId));

        BusinessException.throwIf(page.getRecords().isEmpty(), GlobalErrorCodeEnum.PROBLEM_NOT_FOUND);
        return page.getRecords().getFirst();
    }
}
