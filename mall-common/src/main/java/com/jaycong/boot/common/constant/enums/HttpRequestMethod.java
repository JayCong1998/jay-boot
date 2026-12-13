package com.jaycong.boot.common.constant.enums;

import com.fasterxml.jackson.annotation.JsonValue;

/** 项目支持的 HTTP 请求方法，与前端 HttpMethod 保持一致。 */
public enum HttpRequestMethod {
    GET,
    POST;

    @JsonValue
    public String value() {
        return name();
    }
}
