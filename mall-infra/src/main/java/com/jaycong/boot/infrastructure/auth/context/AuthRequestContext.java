package com.jaycong.boot.infrastructure.auth.context;

public record AuthRequestContext(String ip, String userAgent) {
}
