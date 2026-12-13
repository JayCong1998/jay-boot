package com.jaycong.mall.mail.dto;

import com.jaycong.mall.mail.constant.MailBizType;
import com.jaycong.mall.mail.constant.MailStatus;

public record AdminMailTemplatePageRequest(
        Integer page,
        Integer pageSize,
        String keyword,
        MailBizType bizType,
        String sceneCode,
        MailStatus status
) {
}

