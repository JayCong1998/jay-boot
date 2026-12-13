package com.jaycong.boot.infrastructure.mail.dto;

import com.jaycong.boot.infrastructure.mail.constant.MailBizType;
import com.jaycong.boot.infrastructure.mail.constant.MailStatus;

public record AdminMailTemplatePageRequest(
        Integer page,
        Integer pageSize,
        String keyword,
        MailBizType bizType,
        String sceneCode,
        MailStatus status
) {
}

