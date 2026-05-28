package com.creative.backend.security;

import java.util.List;

public record CurrentUser(
        Long id,
        String username,
        List<String> roles
) {
}
