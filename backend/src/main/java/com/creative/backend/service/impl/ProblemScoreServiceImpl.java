package com.creative.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.creative.backend.controller.problem.param.SaveProblemScoreParam;
import com.creative.backend.controller.problem.vo.DailyProblemRankingRowVO;
import com.creative.backend.controller.problem.vo.ProblemHeatmapCountVO;
import com.creative.backend.controller.problem.vo.ProblemHeatmapDayVO;
import com.creative.backend.controller.problem.vo.ProblemHeatmapVO;
import com.creative.backend.controller.problem.vo.ProblemRankingRowVO;
import com.creative.backend.domain.SysProblemScore;
import com.creative.backend.mapper.SysProblemScoreMapper;
import com.creative.backend.security.CurrentUser;
import com.creative.backend.service.ProblemScoreService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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

    @Override
    public List<DailyProblemRankingRowVO> listDailyRanking(LocalDate date, Long problemId, int limit) {
        LocalDateTime startAt = date.atStartOfDay();
        LocalDateTime endAt = date.plusDays(1).atStartOfDay();
        List<DailyProblemRankingRowVO> rows = scoreMapper.selectDailyProblemRanking(problemId, startAt, endAt, limit);
        for (int index = 0; index < rows.size(); index++) {
            DailyProblemRankingRowVO row = rows.get(index);
            row.setRank(index + 1);
            row.setDisplayName(resolveDisplayName(row.getNickname(), row.getUsername()));
        }
        return rows;
    }

    @Override
    public ProblemHeatmapVO getHeatmap(CurrentUser user, int days) {
        int normalizedDays = Math.max(1, Math.min(days, 366));
        LocalDate today = LocalDate.now();
        LocalDate startDate = today.minusDays(normalizedDays - 1L);
        LocalDateTime startAt = startDate.atStartOfDay();
        LocalDateTime endAt = today.plusDays(1).atStartOfDay();
        Map<LocalDate, ProblemHeatmapCountVO> countsByDate = new HashMap<>();
        for (ProblemHeatmapCountVO count : scoreMapper.selectHeatmapCounts(user.id(), startAt, endAt)) {
            countsByDate.put(count.getSubmitDate(), count);
        }

        List<ProblemHeatmapDayVO> heatmapDays = startDate.datesUntil(today.plusDays(1))
                .map(date -> {
                    ProblemHeatmapCountVO count = countsByDate.get(date);
                    return new ProblemHeatmapDayVO(
                            date,
                            count == null ? 0 : safeCount(count.getSubmitCount()),
                            count == null ? 0 : safeCount(count.getCompletedCount()));
                })
                .toList();

        int totalSubmissions = 0;
        int activeDays = 0;
        int monthSubmissions = 0;
        int monthCompleted = 0;
        int longestStreak = 0;
        int runningStreak = 0;
        LocalDate monthStart = today.withDayOfMonth(1);

        for (ProblemHeatmapDayVO day : heatmapDays) {
            totalSubmissions += day.submitCount();
            if (!day.date().isBefore(monthStart)) {
                monthSubmissions += day.submitCount();
                monthCompleted += day.completedCount();
            }
            if (day.submitCount() > 0) {
                activeDays++;
                runningStreak++;
                longestStreak = Math.max(longestStreak, runningStreak);
            } else {
                runningStreak = 0;
            }
        }

        int currentStreak = 0;
        for (int index = heatmapDays.size() - 1; index >= 0; index--) {
            if (heatmapDays.get(index).submitCount() <= 0) {
                break;
            }
            currentStreak++;
        }

        return new ProblemHeatmapVO(
                heatmapDays,
                totalSubmissions,
                activeDays,
                currentStreak,
                longestStreak,
                monthSubmissions,
                monthCompleted);
    }

    private String resolveDisplayName(ProblemRankingRowVO row) {
        return resolveDisplayName(row.getNickname(), row.getUsername());
    }

    private String resolveDisplayName(String nickname, String username) {
        if (StringUtils.hasText(nickname)) {
            return nickname.trim();
        }
        if (StringUtils.hasText(username)) {
            return username.trim();
        }
        return "匿名用户";
    }

    private int safeCount(Integer count) {
        return count == null ? 0 : count;
    }
}
