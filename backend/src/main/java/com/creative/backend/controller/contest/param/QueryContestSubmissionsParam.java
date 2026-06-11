package com.creative.backend.controller.contest.param;

public record QueryContestSubmissionsParam(
        String status,
        Long problemId,
        String userKeyword
) {
}
