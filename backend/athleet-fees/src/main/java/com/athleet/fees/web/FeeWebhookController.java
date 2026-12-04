package com.athleet.fees.web;

import com.athleet.fees.service.FeePaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/webhooks")
@Tag(name = "Payment Webhooks")
public class FeeWebhookController {

    private final FeePaymentService payments;

    public FeeWebhookController(FeePaymentService payments) {
        this.payments = payments;
    }

    @Operation(summary = "Razorpay payment webhook (verified by X-Razorpay-Signature HMAC-SHA256)")
    @PostMapping("/razorpay")
    @ResponseStatus(HttpStatus.OK)
    public void razorpay(@RequestBody String rawPayload,
                         @RequestHeader(value = "X-Razorpay-Signature", required = false) String signature) {
        payments.handleWebhook(rawPayload, signature);
    }
}
