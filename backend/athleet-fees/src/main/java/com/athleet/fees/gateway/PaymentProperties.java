package com.athleet.fees.gateway;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "athleet.payments")
public record PaymentProperties(
        String provider,
        String razorpayKeyId,
        String razorpayKeySecret,
        String razorpayWebhookSecret) {
}
