package com.creative.backend.security;

import com.creative.backend.security.vo.TokenClaims;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class JwtServiceTest {

    private final JwtService jwtService = new JwtService(
            "test-secret-test-secret-test-secret-test-secret",
            Duration.ofMinutes(15),
            Duration.ofDays(7)
    );

    @Test
    void createsAccessTokenWithUserAndRoles() {
        String token = jwtService.createAccessToken(1L, "admin", List.of("SUPER_ADMIN", "USER"));

        TokenClaims claims = jwtService.parseToken(token);

        assertEquals(1L, claims.userId());
        assertEquals("admin", claims.username());
        assertEquals(List.of("SUPER_ADMIN", "USER"), claims.roles());
        assertEquals("access", claims.tokenType());
    }

    @Test
    void createsRefreshTokenWithoutRoleClaims() {
        String token = jwtService.createRefreshToken(1L, "admin");

        TokenClaims claims = jwtService.parseToken(token);

        assertEquals(1L, claims.userId());
        assertEquals("admin", claims.username());
        assertEquals("refresh", claims.tokenType());
        assertFalse(claims.roles().contains("SUPER_ADMIN"));
    }
}
