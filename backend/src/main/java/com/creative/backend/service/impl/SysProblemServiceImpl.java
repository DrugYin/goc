package com.creative.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.creative.backend.controller.problem.param.QueryProblemsParam;
import com.creative.backend.controller.problem.vo.ProblemUrlVO;
import com.creative.backend.controller.problem.vo.ProblemVO;
import com.creative.backend.domain.SysProblem;
import com.creative.backend.pojo.PageResult;
import com.creative.backend.service.SysProblemService;
import com.creative.backend.mapper.SysProblemMapper;
import com.creative.backend.utils.RedisUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.List;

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
    public PageResult<ProblemVO> getProblemList(QueryProblemsParam param) {
        if (param.getDifficulties() != null && !param.getDifficulties().isEmpty()){
            param.setDifficulties(param.getDifficulties().stream().sorted().toList());
        }
        String cacheKey = "problem:" + param.getDifficulties() + ":page:" + param.getPage() + ":size:" + param.getPageSize();
        if (redisUtil.hasKey(cacheKey)) {
            PageResult<ProblemVO> pageResult = (PageResult<ProblemVO>) redisUtil.get(cacheKey);
            redisUtil.expire(cacheKey, 600);
            log.info("从缓存中获取题目数据, key:{}", cacheKey);
            return pageResult;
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
        PageResult<ProblemVO> pageResult = new PageResult<>(page.getTotal(), collect);
        log.info("从数据库中获取题目数据, key:{}", cacheKey);
        redisUtil.set(cacheKey, pageResult, 600);
        return pageResult;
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
    public ProblemUrlVO getProblemUrl(Long id) {
        SysProblem sysProblem = getBaseMapper().selectById(id);
        return new ProblemUrlVO(sysProblem.getUrl());
    }
}




