package com.creative.backend.controller.auth.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterParam(
        @NotBlank(message = "用户名不能为空")
        @Size(min = 3, max = 32, message = "用户名长度必须在3-32之间")
        String username,

        @NotBlank(message = "密码不能为空")
        String password,

        @Size(max = 50, message = "昵称不能超过50个字符")
        String nickname,

        @Size(max = 100, message = "邮箱不能超过100个字符")
        String email
) {
}
