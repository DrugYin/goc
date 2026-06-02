package com.creative.backend.controller.contest.vo;

public record ContestLoginVO(
        String contestToken,
        Long accountId,
        String realName,
        String grade,
        String className
) {
}
