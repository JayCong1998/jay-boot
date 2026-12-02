package com.jaycong.boot.infrastructure.auth.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import com.jaycong.boot.common.web.ApiResponse;
import com.jaycong.boot.common.web.PageResult;
import com.jaycong.boot.infrastructure.auth.dto.LoginLogItemView;
import com.jaycong.boot.infrastructure.auth.dto.LoginLogQueryRequest;
import com.jaycong.boot.infrastructure.auth.service.LoginLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 登录日志管理接口。 */
@RestController
@Validated
@RequestMapping("/api/admin/logs/logins")
@Tag(name = "登录日志管理", description = "登录日志列表、详情")
@SaCheckRole(value = {"admin", "super_admin"}, mode = SaMode.OR)
public class LoginLogController {

    private final LoginLogService loginLogService;

    public LoginLogController(LoginLogService loginLogService) {
        this.loginLogService = loginLogService;
    }

    @Operation(summary = "分页查询登录日志")
    @GetMapping("/page")
    public ApiResponse<PageResult<LoginLogItemView>> page(@Valid @ModelAttribute LoginLogQueryRequest request) {
        return ApiResponse.success(loginLogService.page(request));
    }

    @Operation(summary = "获取登录日志详情")
    @GetMapping("/{id}")
    public ApiResponse<LoginLogItemView> getById(
            @PathVariable @Positive(message = "日志ID必须大于0") Long id) {
        return ApiResponse.success(loginLogService.getById(id));
    }
}
