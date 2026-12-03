package com.athleet.fees.gateway;

import java.math.BigDecimal;
import java.util.UUID;

/** Strategy for creating online payment orders/links and verifying gateway signatures (Placeholder / Razorpay). */
public interface PaymentGateway {

    String providerName();

    GatewayOrder createOrder(UUID paymentId, String receiptRef, BigDecimal amount, String currency, String description);

    boolean verifyWebhookSignature(String payload, String signature);

    boolean verifyPaymentSignature(String orderId, String gatewayPaymentId, String signature);

    record GatewayOrder(String orderId, String paymentLinkUrl, String keyId) {}
}
