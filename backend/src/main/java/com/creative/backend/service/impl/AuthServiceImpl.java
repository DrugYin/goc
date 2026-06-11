package com.creative.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.creative.backend.controller.auth.param.ChangePasswordParam;
import com.creative.backend.controller.auth.param.LoginParam;
import com.creative.backend.controller.auth.param.RefreshTokenParam;
import com.creative.backend.controller.auth.param.RegisterParam;
import com.creative.backend.controller.auth.param.UpdateProfileParam;
import com.creative.backend.controller.auth.vo.AuthTokenVO;
import com.creative.backend.controller.auth.vo.LoginUserVO;
import com.creative.backend.domain.AuditAction;
import com.creative.backend.domain.SysRefreshToken;
import com.creative.backend.domain.SysRole;
import com.creative.backend.domain.SysUser;
import com.creative.backend.domain.SysUserRole;
import com.creative.backend.exception.BusinessException;
import com.creative.backend.exception.enums.GlobalErrorCodeEnum;
import com.creative.backend.mapper.SysRefreshTokenMapper;
import com.creative.backend.mapper.SysRoleMapper;
import com.creative.backend.mapper.SysUserMapper;
import com.creative.backend.mapper.SysUserRoleMapper;
import com.creative.backend.security.CurrentUser;
import com.creative.backend.security.JwtService;
import com.creative.backend.security.PasswordPolicy;
import com.creative.backend.security.SecurityUtils;
import com.creative.backend.security.vo.TokenClaims;
import com.creative.backend.service.AuditLogService;
import com.creative.backend.service.AuthService;
import com.creative.backend.service.ConfigService;
import com.creative.backend.service.UserRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HexFormat;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysRefreshTokenMapper refreshTokenMapper;
    private final PasswordEncoder passwordEncoder;
    private final PasswordPolicy passwordPolicy;
    private final JwtService jwtService;
    private final UserRoleService userRoleService;
    private final ConfigService configService;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public void register(RegisterParam param) {
        BusinessException.throwIf(!configService.getBoolean("REGISTRATION_ENABLED", true), "注册功能已关闭");
        String username = normalize(param.username());
        BusinessException.throwIf(!passwordPolicy.isValid(param.password()), "密码必须为8-64位，且至少包含字母和数字");
        BusinessException.throwIf(findByUsername(username) != null, GlobalErrorCodeEnum.DATA_DUPLICATE);

        SysRole role = findRole(configService.getValue("DEFAULT_REGISTER_ROLE", SysRole.USER));
        BusinessException.throwIfNull(role, "默认注册角色不存在");

        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(param.password()));
        user.setNickname(StringUtils.hasText(param.nickname()) ? param.nickname().trim() : username);
        user.setEmail(StringUtils.hasText(param.email()) ? param.email().trim() : null);
        user.setStatus(SysUser.ENABLED);
        user.setForcePasswordChange(false);
        userMapper.insert(user);

        SysUserRole userRole = new SysUserRole();
        userRole.setUserId(user.getId());
        userRole.setRoleId(role.getId());
        userRoleMapper.insert(userRole);
        auditLogService.record(user.getId(), AuditAction.REGISTER, "USER", String.valueOf(user.getId()), username);
    }

    @Override
    @Transactional
    public AuthTokenVO login(LoginParam param) {
        SysUser user = findByUsername(normalize(param.username()));
        BusinessException.throwIf(user == null || !passwordEncoder.matches(param.password(), user.getPassword()), "用户名或密码错误");
        BusinessException.throwIf(user.getStatus() == null || user.getStatus() != SysUser.ENABLED, "用户已被禁用");
        AuthTokenVO token = issueTokens(user);
        auditLogService.record(user.getId(), AuditAction.LOGIN, "USER", String.valueOf(user.getId()), user.getUsername());
        return token;
    }

    @Override
    @Transactional
    public AuthTokenVO refresh(RefreshTokenParam param) {
        TokenClaims claims = jwtService.parseToken(param.refreshToken());
        BusinessException.throwIf(!"refresh".equals(claims.tokenType()), "刷新令牌无效");
        SysRefreshToken storedToken = refreshTokenMapper.selectOne(new LambdaQueryWrapper<SysRefreshToken>()
                .eq(SysRefreshToken::getTokenHash, hashToken(param.refreshToken()))
                .eq(SysRefreshToken::getRevoked, false)
                .last("LIMIT 1"));
        BusinessException.throwIf(storedToken == null || storedToken.getExpiresAt().isBefore(LocalDateTime.now()), "刷新令牌已失效");
        storedToken.setRevoked(true);
        refreshTokenMapper.updateById(storedToken);

        SysUser user = userMapper.selectById(claims.userId());
        BusinessException.throwIfNull(user, GlobalErrorCodeEnum.USER_NOT_FOUND);
        return issueTokens(user);
    }

    @Override
    public void logout(RefreshTokenParam param) {
        SysRefreshToken storedToken = refreshTokenMapper.selectOne(new LambdaQueryWrapper<SysRefreshToken>()
                .eq(SysRefreshToken::getTokenHash, hashToken(param.refreshToken()))
                .eq(SysRefreshToken::getRevoked, false)
                .last("LIMIT 1"));
        if (storedToken == null) {
            return;
        }
        storedToken.setRevoked(true);
        refreshTokenMapper.updateById(storedToken);
    }

    @Override
    public LoginUserVO me() {
        CurrentUser currentUser = SecurityUtils.currentUser();
        SysUser user = userMapper.selectById(currentUser.id());
        BusinessException.throwIfNull(user, GlobalErrorCodeEnum.USER_NOT_FOUND);
        return toLoginUserVO(user, currentUser.roles());
    }

    @Override
    @Transactional
    public LoginUserVO updateProfile(UpdateProfileParam param) {
        CurrentUser currentUser = SecurityUtils.currentUser();
        SysUser user = userMapper.selectById(currentUser.id());
        BusinessException.throwIfNull(user, GlobalErrorCodeEnum.USER_NOT_FOUND);

        String nickname = normalize(param.nickname());
        user.setNickname(StringUtils.hasText(nickname) ? nickname : user.getUsername());
        user.setEmail(StringUtils.hasText(param.email()) ? param.email().trim() : null);
        userMapper.updateById(user);

        return toLoginUserVO(user, currentUser.roles());
    }

    @Override
    @Transactional
    public LoginUserVO changePassword(ChangePasswordParam param) {
        CurrentUser currentUser = SecurityUtils.currentUser();
        SysUser user = userMapper.selectById(currentUser.id());
        BusinessException.throwIfNull(user, GlobalErrorCodeEnum.USER_NOT_FOUND);
        BusinessException.throwIf(!passwordEncoder.matches(param.currentPassword(), user.getPassword()), "当前密码错误");
        BusinessException.throwIf(!passwordPolicy.isValid(param.newPassword()), "新密码需为8-64位并包含字母和数字");

        TokenClaims claims = jwtService.parseToken(param.refreshToken());
        BusinessException.throwIf(!"refresh".equals(claims.tokenType()), "刷新令牌无效");
        BusinessException.throwIf(!currentUser.id().equals(claims.userId()), "刷新令牌无效");

        String currentTokenHash = hashToken(param.refreshToken());
        SysRefreshToken currentRefreshToken = refreshTokenMapper.selectOne(new LambdaQueryWrapper<SysRefreshToken>()
                .eq(SysRefreshToken::getTokenHash, currentTokenHash)
                .eq(SysRefreshToken::getUserId, currentUser.id())
                .eq(SysRefreshToken::getRevoked, false)
                .last("LIMIT 1"));
        BusinessException.throwIf(currentRefreshToken == null
                || currentRefreshToken.getExpiresAt().isBefore(LocalDateTime.now()), "刷新令牌已失效");

        user.setPassword(passwordEncoder.encode(param.newPassword()));
        user.setForcePasswordChange(false);
        userMapper.updateById(user);

        List<SysRefreshToken> otherTokens = refreshTokenMapper.selectList(new LambdaQueryWrapper<SysRefreshToken>()
                .eq(SysRefreshToken::getUserId, currentUser.id())
                .eq(SysRefreshToken::getRevoked, false)
                .ne(SysRefreshToken::getTokenHash, currentTokenHash));
        for (SysRefreshToken token : otherTokens) {
            token.setRevoked(true);
            refreshTokenMapper.updateById(token);
        }

        auditLogService.record(currentUser.id(), AuditAction.CHANGE_PASSWORD, "USER", String.valueOf(user.getId()), user.getUsername());
        return toLoginUserVO(user, currentUser.roles());
    }

    private AuthTokenVO issueTokens(SysUser user) {
        List<String> roles = userRoleService.getEnabledRoleCodesByUserId(user.getId());
        String accessToken = jwtService.createAccessToken(user.getId(), user.getUsername(), roles);
        String refreshToken = jwtService.createRefreshToken(user.getId(), user.getUsername());

        SysRefreshToken storedToken = new SysRefreshToken();
        storedToken.setUserId(user.getId());
        storedToken.setTokenHash(hashToken(refreshToken));
        storedToken.setExpiresAt(jwtService.refreshTokenExpiresAt()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime());
        storedToken.setRevoked(false);
        refreshTokenMapper.insert(storedToken);

        return new AuthTokenVO(accessToken, refreshToken, toLoginUserVO(user, roles));
    }

    private LoginUserVO toLoginUserVO(SysUser user, List<String> roles) {
        return new LoginUserVO(
                user.getId(),
                user.getUsername(),
                user.getNickname(),
                user.getEmail(),
                roles,
                Boolean.TRUE.equals(user.getForcePasswordChange())
        );
    }

    private SysUser findByUsername(String username) {
        return userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username)
                .last("LIMIT 1"));
    }

    private SysRole findRole(String code) {
        return roleMapper.selectOne(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getCode, code)
                .eq(SysRole::getStatus, SysUser.ENABLED)
                .last("LIMIT 1"));
    }

    private String normalize(String value) {
        return value == null ? null : value.trim();
    }

    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 不可用", e);
        }
    }
}
