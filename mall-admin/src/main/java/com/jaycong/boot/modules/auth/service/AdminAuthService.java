package com.jaycong.boot.modules.auth.service;

import cn.dev33.satoken.stp.StpUtil;
import com.jaycong.boot.common.constant.enums.AdminUserRole;
import com.jaycong.boot.common.constant.enums.AdminUserStatus;
import com.jaycong.boot.common.exception.BusinessException;
import com.jaycong.boot.common.exception.ErrorCode;
import com.jaycong.boot.infrastructure.auth.context.AuthRequestContext;
import com.jaycong.boot.infrastructure.auth.context.LoginClientType;
import com.jaycong.boot.modules.auth.dto.AuthSessionResponse;
import com.jaycong.boot.modules.auth.dto.AuthTokenResponse;
import com.jaycong.boot.modules.auth.dto.AuthUserView;
import com.jaycong.boot.modules.auth.dto.ChangePasswordRequest;
import com.jaycong.boot.modules.auth.dto.LoginRequest;
import com.jaycong.boot.modules.auth.dto.RegisterRequest;
import com.jaycong.boot.modules.user.entity.UserEntity;
import com.jaycong.boot.modules.user.mapper.UserMapper;
import com.jaycong.boot.modules.user.service.UserAuthenticationSupport;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 处理管理端注册、登录、会话和密码管理。
 */
@Service
public class AdminAuthService {

    private static final int AUTO_USERNAME_MAX_LENGTH = 24;
    private static final int AUTO_USERNAME_MAX_RETRY = 50;

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final UserAuthenticationSupport authenticationSupport;

    public AdminAuthService(UserMapper userMapper,
                            PasswordEncoder passwordEncoder,
                            UserAuthenticationSupport authenticationSupport) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.authenticationSupport = authenticationSupport;
    }

    @Transactional
    public AuthTokenResponse register(RegisterRequest request, AuthRequestContext context) {
        String normalizedEmail = authenticationSupport.normalizeEmail(request.email());
        if (authenticationSupport.findByEmail(normalizedEmail) != null) {
            throw new BusinessException(ErrorCode.CONFLICT, "邮箱已被注册");
        }

        UserEntity user = new UserEntity();
        user.setUsername(resolveUniqueAutoUsername(authenticationSupport.extractEmailPrefix(normalizedEmail)));
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(AdminUserRole.SUPER_ADMIN.value());
        user.setStatus(AdminUserStatus.ACTIVE.value());

        userMapper.insert(user);

        authenticationSupport.bindLoginSession(user, LoginClientType.ADMIN, context, "REGISTER");
        return buildTokenResponse(user);
    }

    @Transactional(noRollbackFor = BusinessException.class)
    public AuthTokenResponse login(LoginRequest request, AuthRequestContext context) {
        UserEntity user = authenticationSupport.authenticate(request.email(), request.password(), context);

        authenticationSupport.bindLoginSession(user, LoginClientType.ADMIN, context, "LOGIN");
        return buildTokenResponse(user);
    }

    public void logout() {
        ensureLogin();
        StpUtil.logout();
    }

    public AuthSessionResponse session() {
        Long loginId = ensureLogin();
        UserEntity user = authenticationSupport.requireUser(loginId);
        return new AuthSessionResponse(
                loginId,
                StpUtil.getTokenValue(),
                StpUtil.getTokenTimeout(),
                toUserView(user)
        );
    }

    public AuthTokenResponse refreshToken() {
        Long loginId = ensureLogin();
        UserEntity user = authenticationSupport.requireUser(loginId);
        StpUtil.login(loginId);
        return buildTokenResponse(user);
    }

    @Transactional
    public void changePassword(ChangePasswordRequest request) {
        Long loginId = ensureLogin();
        UserEntity user = authenticationSupport.requireUser(loginId);
        if (!passwordEncoder.matches(request.oldPassword(), user.getPasswordHash())) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "旧密码不正确");
        }
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userMapper.updateById(user);
    }

    private Long ensureLogin() {
        if (!StpUtil.isLogin()) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "用户未登录");
        }
        return StpUtil.getLoginIdAsLong();
    }

    private AuthTokenResponse buildTokenResponse(UserEntity user) {
        return new AuthTokenResponse(
                StpUtil.getTokenValue(),
                StpUtil.getTokenTimeout(),
                toUserView(user)
        );
    }

    private AuthUserView toUserView(UserEntity user) {
        return new AuthUserView(user.getId(), user.getUsername(), user.getEmail(), user.getStatus());
    }

    private String resolveUniqueAutoUsername(String rawBase) {
        String base = rawBase == null ? null : rawBase.trim();
        if (!StringUtils.hasText(base)) {
            base = "user";
        }
        base = truncate(base, AUTO_USERNAME_MAX_LENGTH);
        String candidate = base;
        for (int i = 0; i <= AUTO_USERNAME_MAX_RETRY; i++) {
            if (i > 0) {
                String suffix = String.valueOf(i);
                int maxBaseLength = Math.max(1, AUTO_USERNAME_MAX_LENGTH - suffix.length());
                candidate = truncate(base, maxBaseLength) + suffix;
            }
            if (authenticationSupport.findByUsername(candidate) == null) {
                return candidate;
            }
        }
        throw new BusinessException(ErrorCode.CONFLICT, "用户名已存在");
    }

    private String truncate(String value, int maxLength) {
        if (value == null) {
            return null;
        }
        if (value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength);
    }
}
