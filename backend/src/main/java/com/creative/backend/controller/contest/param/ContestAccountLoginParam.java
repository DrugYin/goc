package com.creative.backend.controller.contest.param;

import jakarta.validation.constraints.NotBlank;

public record ContestAccountLoginParam(
        @NotBlank(message = "账号不能为空") String username,
        @NotBlank(message = "密码不能为空") String password
) {
}
