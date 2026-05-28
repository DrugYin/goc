package com.creative.backend.controller.auth.vo;

import java.util.List;

public record LoginUserVO(
        Long id,
        String username,
        String nickname,
        List<String> roles,
        boolean forcePasswordChange
) {
}
