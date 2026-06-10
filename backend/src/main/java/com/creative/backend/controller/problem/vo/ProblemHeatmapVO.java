package com.creative.backend.controller.problem.vo;

import java.util.List;

public record ProblemHeatmapVO(
        List<ProblemHeatmapDayVO> days,
        Integer totalSubmissions,
        Integer activeDays,
        Integer currentStreak,
        Integer longestStreak,
        Integer monthSubmissions,
        Integer monthCompleted
) {
}
