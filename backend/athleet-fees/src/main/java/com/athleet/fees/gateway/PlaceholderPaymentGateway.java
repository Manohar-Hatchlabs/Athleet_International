package com.athleet.fees.gateway;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Placeholder gateway used until HR provides Razorpay/FastPay API keys (PAYMENT_PROVIDER=razorpay).
 * Generates local simulated order IDs and payment links without making external network calls.
 */
@Component
@EnableConfigurationProperties(PaymentProperties.class)
@ConditionalOnProperty(name = "athleet.payments.provider", havingValue = "placeholder", matchIfMissing = true)
public class PlaceholderPaymentGateway implements PaymentGateway {

    private static final Logger log = LoggerFactory.getLogger(PlaceholderPaymentGateway.class);

    @PostConstruct
    void init() {
        log.warn("PlaceholderPaymentGateway is active: online payments are simulated locally. Set PAYMENT_PROVIDER=razorpay with API keys for live payments.");
    }

    @Override
    public String providerName() {
        return "placeholder";
    }

    @Override
    public GatewayOrder createOrder(UUID paymentId, String receiptRef, BigDecimal amount, String currency, String description) {
        String orderId = "order_sim_" + paymentId.toString().replace("-", "").substring(0, 14);
        String link = "https://pay.placeholder.local/checkout/" + orderId;
        log.info("[placeholder payment] orderId={} amount={} currency={}", orderId, amount, currency);
        return new GatewayOrder(orderId, link, "rzp_test_placeholder");
    }

    @Override
    public boolean verifyWebhookSignature(String payload, String signature) {
        return "placeholder-valid".equals(signature);
    }

    @Override
    public boolean verifyPaymentSignature(String orderId, String gatewayPaymentId, String signature) {
        return signature != null && !signature.isBlank();
    }
}
