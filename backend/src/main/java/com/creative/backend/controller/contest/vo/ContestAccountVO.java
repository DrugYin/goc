package com.creative.backend.controller.contest.vo;

public record ContestAccountVO(
        Long id,
        String realName,
        String grade,
        String className,
        String username,
        String plainPassword,
        Integer status
) {
}
