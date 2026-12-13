package com.jaycong.mall.product.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record AdminProductSaveRequest(
        @NotBlank(message = "商品名称不能为空")
        @Size(max = 128, message = "商品名称最多128个字符")
        String name,
        @Size(max = 4000, message = "商品详情最多4000个字符")
        String description,
        @Size(max = 512, message = "封面地址最多512个字符")
        String coverUrl,
        @NotNull(message = "售价不能为空")
        @Positive(message = "售价必须大于0")
        @Digits(integer = 19, fraction = 0, message = "售价必须为整数分")
        @DecimalMax(value = "9223372036854775807", message = "售价超出范围")
        BigDecimal price,
        @PositiveOrZero
        Integer lockVersion
) {
}
