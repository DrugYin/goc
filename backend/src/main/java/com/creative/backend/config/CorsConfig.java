package com.creative.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.Arrays;
import java.util.List;

/**
 * CORS跨域配置
 */
@Configuration
public class CorsConfig {

    private static final List<String> DEFAULT_ALLOWED_ORIGINS = List.of(
            "https://cloud-base-2g8b4jrlc57cc781-*.tcloudbaseapp.com",
            "https://cloud-base-2g8b4jrlc57cc781-*.ap-shanghai.app.tcloudbase.com",
            "http://localhost:3000",
            "http://127.0.0.1:3000",
            "http://localhost:5173",
            "http://127.0.0.1:5173",
            "http://localhost:8080",
            "http://127.0.0.1:8080"
    );

    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();

        resolveAllowedOrigins().forEach(config::addAllowedOriginPattern);

        config.addAllowedMethod("*");
        config.addAllowedHeader("*");
        config.setAllowCredentials(false);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        return new CorsFilter(source);
    }

    private List<String> resolveAllowedOrigins() {
        String configuredOrigins = System.getenv("CORS_ALLOWED_ORIGINS");
        if (configuredOrigins == null || configuredOrigins.trim().isEmpty()) {
            return DEFAULT_ALLOWED_ORIGINS;
        }

        return Arrays.stream(configuredOrigins.split(","))
                .map(String::trim)
                .filter(item -> !item.isEmpty())
                .toList();
    }
}
