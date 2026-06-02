package com.creative.backend.controller.contest.vo;

import java.time.LocalDateTime;

public record ContestProblemScoreVO(
        Long problemId,
        Integer score,
        LocalDateTime submitTime
) {
}
