package com.jaycong.boot.infrastructure.auth.dto;

import java.time.LocalDateTime;

/** 登录日志视图，不向接口直接暴露持久化实体。 */
public record LoginLogItemView(
        Long id,
        Long userId,
        String ip,
        String ua,
        Boolean success,
        String reason,
        LocalDateTime createdTime
) {
}
