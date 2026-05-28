package com.creative.backend.security;

import com.creative.backend.domain.SysRole;
import com.creative.backend.domain.SysUser;
import com.creative.backend.mapper.SysUserMapper;
import com.creative.backend.security.vo.TokenClaims;
import com.creative.backend.service.UserRoleService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {


    private final JwtService jwtService;
    private final SysUserMapper userMapper;
    private final UserRoleService userRoleService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String token = resolveBearerToken(request);
        if (StringUtils.hasText(token)) {
            authenticate(token);
        }
        filterChain.doFilter(request, response);
    }

    private void authenticate(String token) {
        try {
            TokenClaims claims = jwtService.parseToken(token);
            if (!"access".equals(claims.tokenType())) {
                return;
            }
            SysUser user = userMapper.selectById(claims.userId());
            if (user == null || user.getStatus() == null || user.getStatus() != SysUser.ENABLED) {
                return;
            }
            List<SysRole> roles = userRoleService.getEnabledRolesByUserId(user.getId());
            List<String> roleCodes = roles.stream().map(SysRole::getCode).toList();
            List<SimpleGrantedAuthority> authorities = new ArrayList<>(roleCodes.stream()
                    .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                    .toList());
            if (roles.stream().anyMatch(r -> Boolean.TRUE.equals(r.getAdminAccess()))) {
                authorities.add(new SimpleGrantedAuthority("ADMIN_ACCESS"));
            }
            CurrentUser principal = new CurrentUser(user.getId(), user.getUsername(), roleCodes);
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(principal, null, authorities);
            SecurityContextHolder.getContext().setAuthentication(authentication);
        } catch (RuntimeException ignored) {
            SecurityContextHolder.clearContext();
        }
    }

    private String resolveBearerToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (!StringUtils.hasText(header) || !header.startsWith("Bearer ")) {
            return null;
        }
        return header.substring(7);
    }
}
