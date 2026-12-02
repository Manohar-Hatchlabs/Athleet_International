package com.athleet.core.notification.service;

import com.athleet.core.common.security.Masking;
import com.athleet.core.notification.domain.MessageChannel;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * DEVELOPMENT ONLY: writes messages to the log instead of sending them, so invite and reset links and placeholder
 * email/SMS dispatches can be inspected locally. Enabled only with athleet.messaging.provider=log.
 */
@Component
@ConditionalOnProperty(name = "athleet.messaging.provider", havingValue = "log")
public class LoggingMessageSender implements MessageSender {

    private static final Logger log = LoggerFactory.getLogger(LoggingMessageSender.class);

    @PostConstruct
    void warn() {
        log.warn("LoggingMessageSender is active: email/SMS messages are logged as placeholders, not sent. Do not use outside local development.");
    }

    @Override
    public void send(OutboundMessage m) {
        String target = m.channel() == MessageChannel.SMS
                ? Masking.phone(m.toPhone())
                : (m.toEmail() != null ? Masking.email(m.toEmail()) : Masking.phone(m.toPhone()));
        log.info("[dev {}] to={} subject={}\n{}", m.channel(), target, m.subject(), m.body());
    }
}
