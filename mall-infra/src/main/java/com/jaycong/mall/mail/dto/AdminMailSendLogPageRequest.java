package com.jaycong.mall.mail.dto;

import com.jaycong.mall.mail.constant.MailBizType;
import com.jaycong.mall.mail.constant.MailSendStatus;

public record AdminMailSendLogPageRequest(
        Integer page,
        Integer pageSize,
        MailBizType bizType,
        String sceneCode,
        String templateCode,
        String recipientEmail,
        MailSendStatus status,
        String startTime,
        String endTime
) {
}

