package com.creative.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.creative.backend.controller.problem.param.SaveProblemScoreParam;
import com.creative.backend.controller.problem.vo.ProblemRankingRowVO;
import com.creative.backend.domain.SysProblemScore;
import com.creative.backend.mapper.SysProblemScoreMapper;
import com.creative.backend.security.CurrentUser;
import com.creative.backend.service.ProblemScoreService;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class ProblemScoreServiceImpl implements ProblemScoreService {

    private final SysProblemScoreMapper scoreMapper;

    @Override
    public SysProblemScore saveScore(SaveProblemScoreParam param, CurrentUser user) {
        SysProblemScore score = new SysProblemScore();
        score.setProblemId(param.getProblemId());
        score.setUserId(user.id());
        score.setScore(param.getScore());
        score.setDetail(param.getDetail());
        score.setRawText(param.getRawText());
        score.setGmtCreate(LocalDateTime.now());
        scoreMapper.insert(score);
        return score;
    }

    @Override
    public SysProblemScore getLatestScore(Long problemId, CurrentUser user) {
        return scoreMapper.selectOne(new LambdaQueryWrapper<SysProblemScore>()
                .eq(SysProblemScore::getProblemId, problemId)
                .eq(SysProblemScore::getUserId, user.id())
                .orderByDesc(SysProblemScore::getGmtCreate)
                .orderByDesc(SysProblemScore::getId)
                .last("LIMIT 1"));
    }

    @Override
    public List<ProblemRankingRowVO> listRanking(int limit) {
        List<ProblemRankingRowVO> rows = scoreMapper.selectProblemRanking(limit);
        for (int index = 0; index < rows.size(); index++) {
            ProblemRankingRowVO row = rows.get(index);
            row.setRank(index + 1);
            row.setDisplayName(resolveDisplayName(row));
        }
        return rows;
    }

    private String resolveDisplayName(ProblemRankingRowVO row) {
        if (StringUtils.hasText(row.getNickname())) {
            return row.getNickname().trim();
        }
        if (StringUtils.hasText(row.getUsername())) {
            return row.getUsername().trim();
        }
        return "匿名用户";
    }
}
