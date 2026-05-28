package com.creative.backend.controller.auth.param;

import jakarta.validation.constraints.NotBlank;

public record LoginParam(
        @NotBlank(message = "用户名不能为空")
        String username,

        @NotBlank(message = "密码不能为空")
        String password
) {
}
