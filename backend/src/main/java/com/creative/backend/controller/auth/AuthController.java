package com.creative.backend.controller.auth;

import com.creative.backend.controller.auth.param.ChangePasswordParam;
import com.creative.backend.controller.auth.param.LoginParam;
import com.creative.backend.controller.auth.param.RefreshTokenParam;
import com.creative.backend.controller.auth.param.RegisterParam;
import com.creative.backend.controller.auth.param.UpdateProfileParam;
import com.creative.backend.controller.auth.vo.AuthTokenVO;
import com.creative.backend.controller.auth.vo.LoginUserVO;
import com.creative.backend.pojo.ResponseResult;
import com.creative.backend.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseResult<Void> register(@Valid @RequestBody RegisterParam param) {
        authService.register(param);
        return ResponseResult.success();
    }

    @PostMapping("/login")
    public ResponseResult<AuthTokenVO> login(@Valid @RequestBody LoginParam param) {
        return ResponseResult.success(authService.login(param));
    }

    @PostMapping("/refresh")
    public ResponseResult<AuthTokenVO> refresh(@Valid @RequestBody RefreshTokenParam param) {
        return ResponseResult.success(authService.refresh(param));
    }

    @PostMapping("/logout")
    public ResponseResult<Void> logout(@Valid @RequestBody RefreshTokenParam param) {
        authService.logout(param);
        return ResponseResult.success();
    }

    @GetMapping("/me")
    public ResponseResult<LoginUserVO> me() {
        return ResponseResult.success(authService.me());
    }

    @PutMapping("/profile")
    public ResponseResult<LoginUserVO> updateProfile(@Valid @RequestBody UpdateProfileParam param) {
        return ResponseResult.success(authService.updateProfile(param));
    }

    @PutMapping("/password")
    public ResponseResult<LoginUserVO> changePassword(@Valid @RequestBody ChangePasswordParam param) {
        return ResponseResult.success(authService.changePassword(param));
    }
}
