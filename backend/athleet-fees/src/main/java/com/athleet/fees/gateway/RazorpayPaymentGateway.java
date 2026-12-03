package com.athleet.fees.gateway;

import com.athleet.core.common.error.BusinessRuleException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Map;
import java.util.UUID;

/** Live Razorpay gateway configured via RAZORPAY_KEY_ID, RAZORPAY_KEY_SECRET, and RAZORPAY_WEBHOOK_SECRET. */
@Component
@EnableConfigurationProperties(PaymentProperties.class)
@ConditionalOnProperty(name = "athleet.payments.provider", havingValue = "razorpay")
public class RazorpayPaymentGateway implements PaymentGateway {

    private final PaymentProperties props;
    private final ObjectMapper mapper;
    private final HttpClient http;

    public RazorpayPaymentGateway(PaymentProperties props, ObjectMapper mapper) {
        this.props = props;
        this.mapper = mapper;
        this.http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    }

    @Override
    public String providerName() {
        return "razorpay";
    }

    @Override
    public GatewayOrder createOrder(UUID paymentId, String receiptRef, BigDecimal amount, String currency, String description) {
        if (blank(props.razorpayKeyId()) || blank(props.razorpayKeySecret())) {
            throw new BusinessRuleException("PAYMENT_NOT_CONFIGURED", "Razorpay API keys are not configured.");
        }
        long subunits = amount.movePointRight(2).longValueExact();
        try {
            String payload = mapper.writeValueAsString(Map.of(
                    "amount", subunits,
                    "currency", currency,
                    "receipt", receiptRef,
                    "notes", Map.of("paymentId", paymentId.toString(), "description", description)));
            String auth = Base64.getEncoder().encodeToString(
                    (props.razorpayKeyId() + ":" + props.razorpayKeySecret()).getBytes(StandardCharsets.UTF_8));
            HttpRequest req = HttpRequest.newBuilder(URI.create("https://api.razorpay.com/v1/orders"))
                    .timeout(Duration.ofSeconds(15))
                    .header("Authorization", "Basic " + auth)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(payload, StandardCharsets.UTF_8))
                    .build();
            HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (res.statusCode() < 200 || res.statusCode() >= 300) {
                throw new BusinessRuleException("GATEWAY_ERROR", "Unable to create Razorpay order.");
            }
            JsonNode root = mapper.readTree(res.body());
            String orderId = root.path("id").asText();
            return new GatewayOrder(orderId, null, props.razorpayKeyId());
        } catch (BusinessRuleException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessRuleException("GATEWAY_ERROR", "Failed to reach Razorpay.");
        }
    }

    @Override
    public boolean verifyWebhookSignature(String payload, String signature) {
        if (blank(props.razorpayWebhookSecret()) || blank(signature) || payload == null) {
            return false;
        }
        return hmacEquals(payload, props.razorpayWebhookSecret(), signature);
    }

    @Override
    public boolean verifyPaymentSignature(String orderId, String gatewayPaymentId, String signature) {
        if (blank(props.razorpayKeySecret()) || blank(orderId) || blank(gatewayPaymentId) || blank(signature)) {
            return false;
        }
        return hmacEquals(orderId + "|" + gatewayPaymentId, props.razorpayKeySecret(), signature);
    }

    private static boolean hmacEquals(String data, String secret, String providedHex) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] digest = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            byte[] expected = HexFormat.of().formatHex(digest).getBytes(StandardCharsets.UTF_8);
            byte[] actual = providedHex.trim().getBytes(StandardCharsets.UTF_8);
            return MessageDigest.isEqual(expected, actual);
        } catch (Exception e) {
            return false;
        }
    }

    private static boolean blank(String s) {
        return s == null || s.isBlank();
    }
}
