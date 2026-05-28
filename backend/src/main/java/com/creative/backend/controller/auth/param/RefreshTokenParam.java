package com.creative.backend.controller.auth.param;

import jakarta.validation.constraints.NotBlank;

public record RefreshTokenParam(
        @NotBlank(message = "刷新令牌不能为空")
        String refreshToken
) {
}
