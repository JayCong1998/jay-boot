package com.jaycong.boot.infrastructure.mail.dto;

import com.jaycong.boot.infrastructure.mail.constant.MailStatus;

public record AdminMailChannelPageRequest(
        Integer page,
        Integer pageSize,
        String keyword,
        MailStatus status
) {
}

