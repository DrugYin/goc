package com.creative.backend.controller.contest.vo;

public record ContestProblemVO(
        Long id,
        String customId,
        String title,
        String url,
        Integer difficulty,
        Integer sortOrder
) {
}
