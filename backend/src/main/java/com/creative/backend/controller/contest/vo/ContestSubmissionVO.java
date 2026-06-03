package com.creative.backend.controller.contest.vo;

import java.time.LocalDateTime;

public record ContestSubmissionVO(
        Long id,
        Long participantId,
        String participantName,
        Long problemId,
        String problemCustomId,
        String problemTitle,
        Integer score,
        String detail,
        LocalDateTime submitTime
) {
}
