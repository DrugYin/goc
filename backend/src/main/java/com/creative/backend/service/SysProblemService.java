package com.creative.backend.service;

import com.creative.backend.controller.problem.param.QueryProblemUrlParam;
import com.creative.backend.controller.problem.param.QueryProblemsParam;
import com.creative.backend.controller.problem.vo.ProblemUrlVO;
import com.creative.backend.controller.problem.vo.ProblemVO;
import com.creative.backend.domain.SysProblem;
import com.baomidou.mybatisplus.extension.service.IService;
import com.creative.backend.pojo.PageResult;

/**
* @author Barbuda
* @description 针对表【sys_problem(题目)】的数据库操作Service
* @createDate 2025-11-12 15:29:23
*/
public interface SysProblemService extends IService<SysProblem> {

    PageResult<ProblemVO> getProblemList(QueryProblemsParam param);

    ProblemUrlVO getProblemUrl(QueryProblemUrlParam param);

}
