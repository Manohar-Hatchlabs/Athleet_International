package com.athleet.core.notification.service;

import com.athleet.core.notification.domain.MessageChannel;

/** An email/SMS to one person. The body may contain secrets (links), so senders must never log it in production. */
public record OutboundMessage(MessageChannel channel, String toEmail, String toPhone, String subject, String body) {

    public OutboundMessage(String toEmail, String toPhone, String subject, String body) {
        this(toEmail != null && !toEmail.isBlank() ? MessageChannel.EMAIL : MessageChannel.SMS,
                toEmail, toPhone, subject, body);
    }
}
