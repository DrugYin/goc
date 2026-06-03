package com.creative.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.creative.backend.controller.problem.param.SaveProblemScoreParam;
import com.creative.backend.domain.SysProblemScore;
import com.creative.backend.mapper.SysProblemScoreMapper;
import com.creative.backend.security.CurrentUser;
import com.creative.backend.service.ProblemScoreService;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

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
}
