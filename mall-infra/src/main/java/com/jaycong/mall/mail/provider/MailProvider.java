package com.jaycong.mall.mail.provider;

import com.jaycong.mall.mail.entity.MailChannelEntity;

public interface MailProvider {

    void send(MailChannelEntity channel, String recipientEmail, String subject, String body, boolean html);
}

