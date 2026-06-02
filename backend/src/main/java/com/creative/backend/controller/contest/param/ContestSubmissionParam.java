package com.creative.backend.controller.contest.param;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ContestSubmissionParam(
        @NotNull(message = "题目ID不能为空") Long problemId,
        @NotNull(message = "得分不能为空") @Min(0) @Max(100) Integer score,
        @NotBlank(message = "测评详情不能为空") String detail,
        @NotBlank(message = "原始结果不能为空") String rawText
) {
}
