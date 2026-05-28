package com.creative.backend.security;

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

    private static final int ENABLED_STATUS = 1;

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
            if (user == null || user.getStatus() == null || user.getStatus() != ENABLED_STATUS) {
                return;
            }
            List<String> roles = userRoleService.getEnabledRoleCodesByUserId(user.getId());
            List<SimpleGrantedAuthority> authorities = new ArrayList<>(roles.stream()
                    .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                    .toList());
            if (userRoleService.hasAdminAccess(user.getId())) {
                authorities.add(new SimpleGrantedAuthority("ADMIN_ACCESS"));
            }
            CurrentUser principal = new CurrentUser(user.getId(), user.getUsername(), roles);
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
