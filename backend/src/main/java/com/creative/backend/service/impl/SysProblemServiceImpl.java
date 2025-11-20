package com.creative.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.creative.backend.controller.problem.param.QueryProblemsParam;
import com.creative.backend.controller.problem.vo.ProblemUrlVO;
import com.creative.backend.controller.problem.vo.ProblemVO;
import com.creative.backend.domain.SysProblem;
import com.creative.backend.pojo.PageResult;
import com.creative.backend.annotation.Cache;
import com.creative.backend.annotation.CacheEvict;
import com.creative.backend.exception.BusinessException;
import com.creative.backend.exception.enums.GlobalErrorCodeEnum;
import com.creative.backend.service.CacheService;
import com.creative.backend.service.SysProblemService;
import com.creative.backend.mapper.SysProblemMapper;
import com.creative.backend.utils.RedisUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
* @author Barbuda
* @description 针对表【sys_problem(题目)】的数据库操作Service实现
* @createDate 2025-11-12 15:29:23
*/
@Primary
@Service
@RequiredArgsConstructor
@Slf4j(topic = "SysProblemServiceImpl")
public class SysProblemServiceImpl extends ServiceImpl<SysProblemMapper, SysProblem>
    implements SysProblemService {

    private final RedisUtil redisUtil;
    private final CacheService cacheService;

    /**
     * 获取题目列表分页数据
     *
     * @param param 查询参数，包含分页信息、搜索关键字和难度列表
     * @return 题目分页结果，包含题目列表和总数
     * <p>
     * 实现逻辑：
     * 1. 首先检查Redis缓存中是否存在该查询条件的结果
     * 2. 如果存在则直接返回缓存结果，并刷新缓存过期时间
     * 3. 如果不存在则查询数据库，将结果存入缓存后返回
     * 4. 查询条件包括：标题或自定义ID模糊匹配、难度筛选
     * 5. 结果按自定义ID升序排列
     */

    @Override
    @Cache(value = "problem::list", key = "#param.difficulties + ':' + #param.page + ':' + #param.pageSize + ':' + #param.searchStr", expire = 600)
    public PageResult<ProblemVO> getProblemList(QueryProblemsParam param) {
        if (param.getDifficulties() != null && !param.getDifficulties().isEmpty()){
            param.setDifficulties(param.getDifficulties().stream().sorted().toList());
        }
        
        Page<SysProblem> page = page(
                new Page<>(param.getPage(), param.getPageSize()),
                new LambdaQueryWrapper<SysProblem>()
                        .and(param.getSearchStr() != null,
                                item -> item.like(SysProblem::getTitle, param.getSearchStr())
                                        .or()
                                        .like(SysProblem::getCustomId, param.getSearchStr())
                        )
                        .and(param.getDifficulties() != null && !param.getDifficulties().isEmpty(),
                                item -> item.in(SysProblem::getDifficulty, param.getDifficulties())
                        )
                        .orderByAsc(SysProblem::getCustomId)
        );
        
        List<ProblemVO> collect = page.getRecords().stream().map(item -> {
            ProblemVO vo = new ProblemVO();
            vo.setId(item.getId());
            vo.setCustomId(item.getCustomId());
            vo.setTitle(item.getTitle());
            vo.setUrl(item.getUrl());
            vo.setDifficulty(item.getDifficulty());
            return vo;
        }).toList();
        
        return new PageResult<>(page.getTotal(), collect);
    }

    /**
     * 根据题目ID获取题目URL
     *
     * @param id 查询参数，包含题目ID
     * @return 题目URL视图对象
     * <p>
     * 实现逻辑：
     * 1. 根据传入的题目ID从数据库查询题目记录
     * 2. 将查询结果中的URL封装成ProblemUrlVO对象返回
     */

    @Override
    @Cache(value = "problem::url", key = "#id", expire = 3600)
    public ProblemUrlVO getProblemUrl(Long id) {
        SysProblem problem = getBaseMapper().selectById(id);
        BusinessException.throwIfNull(problem, GlobalErrorCodeEnum.PROBLEM_NOT_FOUND);
        return new ProblemUrlVO(problem.getUrl());
    }

    @Override
    public ProblemUrlVO getRandomProblem() {
        // 使用分页查询获取随机记录
        Long count = getBaseMapper().selectCount(new LambdaQueryWrapper<SysProblem>());
        BusinessException.throwIf(count == 0, GlobalErrorCodeEnum.PROBLEM_NOT_FOUND);
        
        // 生成随机页码（每页1条记录）
        int randomPage = ThreadLocalRandom.current().nextInt(1, count.intValue() + 1);
        
        // 使用分页查询获取随机记录
        Page<SysProblem> page = getBaseMapper().selectPage(
            new Page<>(randomPage, 1),
            new LambdaQueryWrapper<SysProblem>()
                .orderByAsc(SysProblem::getId)
        );
        
        BusinessException.throwIf(page.getRecords().isEmpty(), GlobalErrorCodeEnum.PROBLEM_NOT_FOUND);
        
        return new ProblemUrlVO(page.getRecords().getFirst().getUrl());
    }
}




