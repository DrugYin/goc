package com.creative.backend.controller.contest.vo;

import java.time.LocalDateTime;
import java.util.List;

public record ContestRankingRowVO(
        Long participantId,
        String participantName,
        String grade,
        String className,
        Integer totalScore,
        LocalDateTime finishTime,
        List<ContestProblemScoreVO> problemScores
) {
}
