package com.creative.backend.service;

import com.creative.backend.controller.auth.param.ChangePasswordParam;
import com.creative.backend.controller.auth.param.LoginParam;
import com.creative.backend.controller.auth.param.RefreshTokenParam;
import com.creative.backend.controller.auth.param.RegisterParam;
import com.creative.backend.controller.auth.param.UpdateProfileParam;
import com.creative.backend.controller.auth.vo.AuthTokenVO;
import com.creative.backend.controller.auth.vo.LoginUserVO;

public interface AuthService {

    void register(RegisterParam param);

    AuthTokenVO login(LoginParam param);

    AuthTokenVO refresh(RefreshTokenParam param);

    void logout(RefreshTokenParam param);

    LoginUserVO me();

    LoginUserVO updateProfile(UpdateProfileParam param);

    LoginUserVO changePassword(ChangePasswordParam param);
}
