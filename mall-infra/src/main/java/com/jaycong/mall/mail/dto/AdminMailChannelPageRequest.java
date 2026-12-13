package com.jaycong.mall.mail.dto;

import com.jaycong.mall.mail.constant.MailStatus;

public record AdminMailChannelPageRequest(
        Integer page,
        Integer pageSize,
        String keyword,
        MailStatus status
) {
}

