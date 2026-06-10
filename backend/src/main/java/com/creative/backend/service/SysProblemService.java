package com.creative.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.creative.backend.controller.problem.vo.DailyProblemVO;
import com.creative.backend.controller.problem.param.QueryProblemsParam;
import com.creative.backend.controller.problem.vo.ProblemUrlVO;
import com.creative.backend.controller.problem.vo.ProblemVO;
import com.creative.backend.domain.SysProblem;
import com.creative.backend.pojo.PageResult;

public interface SysProblemService extends IService<SysProblem> {

    PageResult<ProblemVO> getProblemList(QueryProblemsParam param);

    ProblemUrlVO getProblemUrl(Long id);

    ProblemUrlVO getRandomProblem();

    DailyProblemVO getDailyProblem();
}
