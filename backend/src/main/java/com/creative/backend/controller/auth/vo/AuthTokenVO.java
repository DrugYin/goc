package com.creative.backend.controller.auth.vo;

public record AuthTokenVO(
        String accessToken,
        String refreshToken,
        LoginUserVO user
) {
}
