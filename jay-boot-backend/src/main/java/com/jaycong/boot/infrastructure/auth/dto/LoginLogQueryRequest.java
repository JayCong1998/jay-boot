package com.jaycong.boot.infrastructure.auth.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;

/** 登录日志分页筛选参数，时间格式为 yyyy-MM-dd HH:mm:ss。 */
public record LoginLogQueryRequest(
        @Min(value = 1, message = "页码不能小于1") Integer page,
        @Min(value = 1, message = "每页条数不能小于1")
        @Max(value = 100, message = "每页条数不能超过100") Integer pageSize,
        Long userId,
        @Size(max = 64, message = "IP长度不能超过64个字符") String ip,
        Boolean success,
        @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
        @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime
) {
    public LoginLogQueryRequest {
        page = page != null ? page : 1;
        pageSize = pageSize != null ? pageSize : 20;
    }
}
