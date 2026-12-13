package com.jaycong.boot.modules.auth.service;

import cn.dev33.satoken.stp.StpUtil;
import com.jaycong.boot.common.constant.enums.AdminUserRole;
import com.jaycong.boot.common.constant.enums.AdminUserStatus;
import com.jaycong.boot.common.exception.BusinessException;
import com.jaycong.boot.common.exception.ErrorCode;
import com.jaycong.boot.common.util.ValidateUtil;
import com.jaycong.boot.infrastructure.auth.context.AuthRequestContext;
import com.jaycong.boot.infrastructure.auth.context.LoginClientType;
import com.jaycong.boot.modules.auth.dto.SiteAuthSessionResponse;
import com.jaycong.boot.modules.auth.dto.SiteAuthUserView;
import com.jaycong.boot.modules.auth.dto.SiteLoginRequest;
import com.jaycong.boot.modules.auth.dto.SiteRegisterRequest;
import com.jaycong.boot.modules.user.entity.UserEntity;
import com.jaycong.boot.modules.user.mapper.UserMapper;
import com.jaycong.boot.modules.user.service.UserAuthenticationSupport;
import java.time.ZoneId;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 处理商城端注册、登录、当前用户查询和登出。
 */
@Service
public class PortalAuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final UserAuthenticationSupport authenticationSupport;

    public PortalAuthService(UserMapper userMapper,
                             PasswordEncoder passwordEncoder,
                             UserAuthenticationSupport authenticationSupport) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.authenticationSupport = authenticationSupport;
    }

    @Transactional
    public SiteAuthSessionResponse register(SiteRegisterRequest request, AuthRequestContext context) {
        String normalizedEmail = authenticationSupport.normalizeEmail(request.email());
        String normalizedUsername = request.username() == null ? null : request.username().trim();
        if (authenticationSupport.findByEmail(normalizedEmail) != null) {
            throw new BusinessException(ErrorCode.CONFLICT, "邮箱已被注册");
        }
        if (authenticationSupport.findByUsername(normalizedUsername) != null) {
            throw new BusinessException(ErrorCode.CONFLICT, "用户名已存在");
        }

        UserEntity user = new UserEntity();
        user.setUsername(normalizedUsername);
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(AdminUserRole.USER.value());
        user.setStatus(AdminUserStatus.ACTIVE.value());
        userMapper.insert(user);

        authenticationSupport.bindLoginSession(user, LoginClientType.SITE, context, "REGISTER");
        return buildSiteSessionResponse(user);
    }

    @Transactional(noRollbackFor = BusinessException.class)
    public SiteAuthSessionResponse login(SiteLoginRequest request, AuthRequestContext context) {
        UserEntity user = authenticationSupport.authenticate(request.email(), request.password(), context);

        authenticationSupport.bindLoginSession(user, LoginClientType.SITE, context, "LOGIN");
        return buildSiteSessionResponse(user);
    }

    public SiteAuthUserView meByToken(String token) {
        Long loginId = resolveLoginIdByToken(token);
        UserEntity user = authenticationSupport.requireUser(loginId);
        return toSiteUserView(user);
    }

    public void logoutByToken(String token) {
        String normalizedToken = normalizeToken(token);
        ValidateUtil.notBlank(normalizedToken, "token 不能为空");
        StpUtil.logoutByTokenValue(normalizedToken);
    }

    private String normalizeToken(String token) {
        return token == null ? null : token.trim();
    }

    private SiteAuthSessionResponse buildSiteSessionResponse(UserEntity user) {
        return new SiteAuthSessionResponse(StpUtil.getTokenValue(), toSiteUserView(user));
    }

    private SiteAuthUserView toSiteUserView(UserEntity user) {
        String username = StringUtils.hasText(user.getUsername())
                ? user.getUsername()
                : authenticationSupport.extractEmailPrefix(user.getEmail());
        String createdAt = user.getCreatedTime() == null
                ? null
                : user.getCreatedTime().atZone(ZoneId.systemDefault()).toInstant().toString();
        return new SiteAuthUserView(user.getId(), username, user.getEmail(), createdAt);
    }

    private Long resolveLoginIdByToken(String token) {
        String normalizedToken = normalizeToken(token);
        if (!StringUtils.hasText(normalizedToken)) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "用户未登录");
        }
        Object loginId = StpUtil.getLoginIdByToken(normalizedToken);
        if (loginId == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "用户未登录");
        }
        if (loginId instanceof Number number) {
            return number.longValue();
        }
        try {
            return Long.parseLong(loginId.toString());
        } catch (NumberFormatException ex) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "用户未登录");
        }
    }
}
