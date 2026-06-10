package com.creative.backend.service;

import com.creative.backend.controller.problem.param.SaveProblemScoreParam;
import com.creative.backend.controller.problem.vo.DailyProblemRankingRowVO;
import com.creative.backend.controller.problem.vo.ProblemHeatmapVO;
import com.creative.backend.controller.problem.vo.ProblemRankingRowVO;
import com.creative.backend.domain.SysProblemScore;
import com.creative.backend.security.CurrentUser;
import java.time.LocalDate;
import java.util.List;

public interface ProblemScoreService {

    SysProblemScore saveScore(SaveProblemScoreParam param, CurrentUser user);

    SysProblemScore getLatestScore(Long problemId, CurrentUser user);

    List<ProblemRankingRowVO> listRanking(int limit);

    List<DailyProblemRankingRowVO> listDailyRanking(LocalDate date, Long problemId, int limit);

    ProblemHeatmapVO getHeatmap(CurrentUser user, int days);
}
