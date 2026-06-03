package com.creative.backend.controller.auth.param;

import jakarta.validation.constraints.Size;

public record UpdateProfileParam(
        @Size(max = 50, message = "昵称不能超过50个字符")
        String nickname,

        @Size(max = 100, message = "邮箱不能超过100个字符")
        String email
) {
}
