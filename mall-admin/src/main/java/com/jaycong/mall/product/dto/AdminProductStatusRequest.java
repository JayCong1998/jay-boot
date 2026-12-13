package com.jaycong.mall.product.dto;

import com.jaycong.mall.constant.enums.ProductStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record AdminProductStatusRequest(
        @NotNull ProductStatus status,
        @NotNull @PositiveOrZero Integer lockVersion
) {
}
