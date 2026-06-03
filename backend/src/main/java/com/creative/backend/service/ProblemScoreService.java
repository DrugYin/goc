package com.creative.backend.service;

import com.creative.backend.controller.problem.param.SaveProblemScoreParam;
import com.creative.backend.domain.SysProblemScore;
import com.creative.backend.security.CurrentUser;

public interface ProblemScoreService {

    SysProblemScore saveScore(SaveProblemScoreParam param, CurrentUser user);

    SysProblemScore getLatestScore(Long problemId, CurrentUser user);
}
