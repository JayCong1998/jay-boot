package com.jaycong.mall.product.controller.admin;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import com.jaycong.mall.constant.enums.ProductStatus;
import com.jaycong.mall.web.ApiResponse;
import com.jaycong.mall.web.PageResult;
import com.jaycong.mall.product.dto.AdminProductSaveRequest;
import com.jaycong.mall.product.dto.AdminProductStatusRequest;
import com.jaycong.mall.product.dto.AdminProductView;
import com.jaycong.mall.product.service.AdminProductService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/products")
@Validated
@Tag(name = "管理端商品管理")
@SaCheckRole(value = {"admin", "super_admin"}, mode = SaMode.OR)
public class AdminProductController {

    private final AdminProductService productService;

    public AdminProductController(AdminProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/page")
    public ApiResponse<PageResult<AdminProductView>> page(
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int pageSize,
            @RequestParam(required = false) @Size(max = 128) String keyword,
            @RequestParam(required = false) ProductStatus status) {
        return ApiResponse.success(productService.page(page, pageSize, keyword, status));
    }

    @GetMapping("/{id}")
    public ApiResponse<AdminProductView> detail(@PathVariable Long id) {
        return ApiResponse.success(productService.detail(id));
    }

    @PostMapping
    public ApiResponse<Void> create(@Valid @RequestBody AdminProductSaveRequest request) {
        productService.create(request);
        return ApiResponse.success(null);
    }

    @PostMapping("/{id}")
    public ApiResponse<Void> update(@PathVariable Long id, @Valid @RequestBody AdminProductSaveRequest request) {
        productService.update(id, request);
        return ApiResponse.success(null);
    }

    @PostMapping("/{id}/status")
    public ApiResponse<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody AdminProductStatusRequest request) {
        productService.updateStatus(id, request);
        return ApiResponse.success(null);
    }
}
