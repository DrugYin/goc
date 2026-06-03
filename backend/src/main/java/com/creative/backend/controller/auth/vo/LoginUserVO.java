package com.creative.backend.controller.auth.vo;

import java.util.List;

public record LoginUserVO(
        Long id,
        String username,
        String nickname,
        String email,
        List<String> roles,
        boolean forcePasswordChange
) {
}
