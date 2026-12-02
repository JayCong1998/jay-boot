package com.jaycong.boot.infrastructure.mail.provider;

import com.jaycong.boot.infrastructure.mail.entity.MailChannelEntity;

public interface MailProvider {

    void send(MailChannelEntity channel, String recipientEmail, String subject, String body, boolean html);
}

