package com.creative.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.creative.backend.controller.problem.param.QueryProblemParam;
import com.creative.backend.controller.problem.vo.ProblemVO;
import com.creative.backend.domain.SysProblem;
import com.creative.backend.pojo.PageResult;
import com.creative.backend.service.SysProblemService;
import com.creative.backend.mapper.SysProblemMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author Barbuda
* @description 针对表【sys_problem(题目)】的数据库操作Service实现
* @createDate 2025-11-12 15:29:23
*/
@Service
public class SysProblemServiceImpl extends ServiceImpl<SysProblemMapper, SysProblem>
    implements SysProblemService {

    @Override
    public PageResult<ProblemVO> getProblemList(QueryProblemParam param) {
        Page<SysProblem> page = page(
                new Page<>(param.getPage(), param.getPageSize()),
                new LambdaQueryWrapper<SysProblem>()
                        .and(param.getSearchStr() != null,
                                item -> item.like(SysProblem::getTitle, param.getSearchStr())
                                        .or()
                                        .like(SysProblem::getCustomId, param.getSearchStr())
                        )
                        .orderByAsc(SysProblem::getCustomId)
        );
        List<ProblemVO> collect = page.getRecords().stream().map(item -> {
            ProblemVO vo = new ProblemVO();
            vo.setId(item.getCustomId());
            vo.setTitle(item.getTitle());
            vo.setUrl(item.getUrl());
            vo.setDifficulty(item.getDifficulty());
            return vo;
        }).toList();
        return new PageResult<>(collect.size(), collect);
    }
}




