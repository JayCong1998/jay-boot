package com.jaycong.boot.modules.user.service;

import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.SaLoginModel;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jaycong.boot.common.constant.enums.AdminUserStatus;
import com.jaycong.boot.common.exception.BusinessException;
import com.jaycong.boot.common.exception.ErrorCode;
import com.jaycong.boot.infrastructure.auth.context.AuthRequestContext;
import com.jaycong.boot.infrastructure.auth.context.LoginClientType;
import com.jaycong.boot.infrastructure.auth.context.LoginPrincipal;
import com.jaycong.boot.infrastructure.auth.context.LoginSessionKeys;
import com.jaycong.boot.infrastructure.auth.service.LoginLogService;
import com.jaycong.boot.modules.user.entity.UserEntity;
import com.jaycong.boot.modules.user.mapper.UserMapper;
import java.time.LocalDateTime;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 提供管理端和商城端共用的账号查询、凭据校验和会话绑定。
 */
@Component
public class UserAuthenticationSupport {

    private final UserMapper userMapper;
    private final LoginLogService loginLogService;
    private final PasswordEncoder passwordEncoder;

    public UserAuthenticationSupport(UserMapper userMapper,
                                     LoginLogService loginLogService,
                                     PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.loginLogService = loginLogService;
        this.passwordEncoder = passwordEncoder;
    }

    public UserEntity authenticate(String email, String password, AuthRequestContext context) {
        String normalizedEmail = normalizeEmail(email);
        UserEntity user = findByEmail(normalizedEmail);
        if (user == null) {
            recordLoginLog(null, context, false, "EMAIL_NOT_FOUND");
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "邮箱或密码错误");
        }

        if (!AdminUserStatus.ACTIVE.value().equalsIgnoreCase(user.getStatus())) {
            recordLoginLog(user.getId(), context, false, "USER_INACTIVE");
            throw new BusinessException(ErrorCode.FORBIDDEN, "用户状态不可用");
        }

        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            recordLoginLog(user.getId(), context, false, "PASSWORD_MISMATCH");
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "邮箱或密码错误");
        }
        return user;
    }

    public String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    public UserEntity findByEmail(String email) {
        return userMapper.selectOne(new LambdaQueryWrapper<UserEntity>()
                .eq(UserEntity::getEmail, email)
                .last("limit 1"));
    }

    public UserEntity findByUsername(String username) {
        return userMapper.selectOne(new LambdaQueryWrapper<UserEntity>()
                .eq(UserEntity::getUsername, username)
                .last("limit 1"));
    }

    public void bindLoginSession(UserEntity user,
                                 LoginClientType clientType,
                                 AuthRequestContext context,
                                 String loginAction) {
        LocalDateTime loginTime = LocalDateTime.now();
        SaLoginModel loginModel = new SaLoginModel()
                .setExtra(LoginSessionKeys.LOGIN_TYPE, loginAction)
                .setExtra(LoginSessionKeys.LOGIN_REASON, loginAction)
                .setExtra(LoginSessionKeys.CLIENT_TYPE, clientType.name())
                .setExtra(LoginSessionKeys.LOGIN_TIME, loginTime);
        if (context != null && StringUtils.hasText(context.ip())) {
            loginModel.setExtra(LoginSessionKeys.LOGIN_IP, context.ip());
        }
        if (context != null && StringUtils.hasText(context.userAgent())) {
            loginModel.setExtra(LoginSessionKeys.LOGIN_UA, context.userAgent());
        }

        StpUtil.login(user.getId(), loginModel);
        SaSession session = StpUtil.getTokenSession();
        if (session == null) {
            return;
        }

        String loginIp = context == null ? null : context.ip();
        String loginUa = context == null ? null : context.userAgent();
        LoginPrincipal principal = new LoginPrincipal(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole(),
                clientType,
                loginIp,
                loginUa,
                loginTime
        );
        session.set(LoginSessionKeys.LOGIN_PRINCIPAL, principal);
        session.set(LoginSessionKeys.LOGIN_IP, loginIp);
        session.set(LoginSessionKeys.LOGIN_UA, loginUa);
        session.set(LoginSessionKeys.LOGIN_TYPE, clientType.name());
        session.set(LoginSessionKeys.CLIENT_TYPE, clientType.name());
        session.set(LoginSessionKeys.LOGIN_TIME, loginTime);
    }

    public UserEntity requireUser(Long userId) {
        UserEntity user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "用户不存在");
        }
        return user;
    }

    public String extractEmailPrefix(String email) {
        if (!StringUtils.hasText(email)) {
            return "user";
        }
        int index = email.indexOf('@');
        if (index <= 0) {
            return email;
        }
        return email.substring(0, index);
    }

    private void recordLoginLog(Long userId, AuthRequestContext context, boolean success, String reason) {
        loginLogService.record(
                userId,
                context == null ? null : context.ip(),
                context == null ? null : context.userAgent(),
                success,
                reason
        );
    }
}
