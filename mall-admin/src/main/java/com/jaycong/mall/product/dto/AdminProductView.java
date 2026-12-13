package com.jaycong.mall.product.dto;

import com.jaycong.mall.constant.enums.ProductStatus;
import java.time.LocalDateTime;

public record AdminProductView(
        Long id,
        String name,
        String description,
        String coverUrl,
        Long price,
        ProductStatus status,
        Integer lockVersion,
        LocalDateTime updatedTime
) {
}
