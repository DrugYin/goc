package com.creative.backend.security.vo;

import java.time.Instant;
import java.util.List;

public record TokenClaims(
        Long userId,
        String username,
        List<String> roles,
        String tokenType,
        Instant expiresAt
) {
}
