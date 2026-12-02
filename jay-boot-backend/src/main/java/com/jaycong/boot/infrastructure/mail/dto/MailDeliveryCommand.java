package com.jaycong.boot.infrastructure.mail.dto;

import com.jaycong.boot.infrastructure.mail.constant.MailBizType;
import java.util.Map;

public record MailDeliveryCommand(
        MailBizType bizType,
        String sceneCode,
        String templateCode,
        String recipientEmail,
        Map<String, Object> variables,
        String bizKey,
        String traceId,
        boolean strictMode
) {
}

