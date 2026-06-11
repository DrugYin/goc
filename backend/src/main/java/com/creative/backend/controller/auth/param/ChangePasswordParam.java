package com.creative.backend.controller.auth.param;

import jakarta.validation.constraints.NotBlank;

public record ChangePasswordParam(
        @NotBlank(message = "当前密码不能为空")
        String currentPassword,

        @NotBlank(message = "新密码不能为空")
        String newPassword,

        @NotBlank(message = "刷新令牌不能为空")
        String refreshToken
) {
}
