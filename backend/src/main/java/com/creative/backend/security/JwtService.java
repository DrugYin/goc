package com.creative.backend.security;

import com.creative.backend.security.vo.TokenClaims;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class JwtService {

    private final SecretKey secretKey;
    private final Duration accessTokenTtl;
    private final Duration refreshTokenTtl;

    private static final String DEFAULT_SECRET = "change-me-change-me-change-me-change-me";

    public JwtService(
            @Value("${security.jwt.secret:change-me-change-me-change-me-change-me}") String secret,
            @Value("${security.jwt.access-token-ttl:PT15M}") Duration accessTokenTtl,
            @Value("${security.jwt.refresh-token-ttl:P7D}") Duration refreshTokenTtl) {
        if (DEFAULT_SECRET.equals(secret)) {
            throw new IllegalStateException(
                    "JWT 密钥使用了默认值，请在 application.yml 中设置 security.jwt.secret");
        }
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessTokenTtl = accessTokenTtl;
        this.refreshTokenTtl = refreshTokenTtl;
    }

    public String createAccessToken(Long userId, String username, List<String> roles) {
        return createToken(userId, username, roles, "access", accessTokenTtl);
    }

    public String createRefreshToken(Long userId, String username) {
        return createToken(userId, username, List.of(), "refresh", refreshTokenTtl);
    }

    public String createContestToken(Long accountId, String username) {
        return createToken(accountId, username, List.of(), "contest", refreshTokenTtl);
    }

    public Instant refreshTokenExpiresAt() {
        return Instant.now().plus(refreshTokenTtl);
    }

    public TokenClaims parseToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        Long userId = Long.valueOf(claims.getSubject());
        String username = claims.get("username", String.class);
        String tokenType = claims.get("tokenType", String.class);
        List<String> roles = claims.get("roles", List.class);
        return new TokenClaims(userId, username, roles == null ? List.of() : roles, tokenType, claims.getExpiration().toInstant());
    }

    private String createToken(Long userId, String username, List<String> roles, String tokenType, Duration ttl) {
        Instant now = Instant.now();
        Instant expiresAt = now.plus(ttl);

        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("username", username)
                .claim("roles", roles)
                .claim("tokenType", tokenType)
                .id(UUID.randomUUID().toString())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .signWith(secretKey)
                .compact();
    }
}
