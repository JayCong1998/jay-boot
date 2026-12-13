package com.jaycong.boot.modules.dashboard.controller.admin;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import com.jaycong.boot.common.web.ApiResponse;
import com.jaycong.boot.modules.dashboard.dto.DashboardOverviewResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.jaycong.boot.modules.dashboard.service.AdminDashboardService;

/**
 * 管理端仪表盘控制器
 */
@RestController
@RequestMapping("/api/admin/dashboard")
@Validated
@Tag(name = "管理端仪表盘", description = "仪表盘总览数据")
@SaCheckRole(value = {"admin", "super_admin"}, mode = SaMode.OR)
public class AdminDashboardController {

    private final AdminDashboardService dashboardService;

    public AdminDashboardController(AdminDashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @Operation(summary = "获取仪表盘总览数据")
    @GetMapping("/overview")
    public ApiResponse<DashboardOverviewResponse> overview(
            @RequestParam(value = "range", required = false, defaultValue = "7d") String range) {
        DashboardOverviewResponse response = dashboardService.overview(range);
        return ApiResponse.success(response);
    }

}
