package com.childmind.backend.controller;

import com.childmind.backend.enums.PaymentMethod;
import com.childmind.backend.paymob.PaymobHmacVerifier;
import com.childmind.backend.service.PaymentService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

/**
 * Paymob redirects the user here after payment (configure the same URL in the Paymob dashboard).
 */
@RestController
@RequestMapping("/api/payments/paymob")
public class PaymobCallbackController {

    private final PaymobHmacVerifier paymobHmacVerifier;
    private final PaymentService paymentService;

    public PaymobCallbackController(PaymobHmacVerifier paymobHmacVerifier, PaymentService paymentService) {
        this.paymobHmacVerifier = paymobHmacVerifier;
        this.paymentService = paymentService;
    }

    @GetMapping("/callback")
    public ResponseEntity<Map<String, Object>> callback(HttpServletRequest request) {
        Map<String, String> params = PaymobHmacVerifier.flattenQuery(request.getParameterMap());

        if (!paymobHmacVerifier.isValidResponseHmac(params)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "invalid_hmac"));
        }

        if (!"true".equalsIgnoreCase(params.getOrDefault("success", ""))) {
            return ResponseEntity.ok(Map.of("status", "failed", "message", "payment_not_successful"));
        }

        String merchantOrderId = params.get("merchant_order_id");
        if (merchantOrderId == null || merchantOrderId.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "missing_merchant_order_id"));
        }

        UUID sessionId;
        try {
            sessionId = UUID.fromString(merchantOrderId);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", "invalid_merchant_order_id"));
        }

        String txId = params.getOrDefault("id", params.get("transaction_id"));
        if (txId == null || txId.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "missing_transaction_id"));
        }

        PaymentMethod method = mapPaymentMethod(params);
        paymentService.completePaymentFromPaymob(sessionId, txId, method);
        return ResponseEntity.ok(Map.of("status", "ok"));
    }

    private static PaymentMethod mapPaymentMethod(Map<String, String> params) {
        String type = params.getOrDefault("source_data.type", "").toLowerCase();
        if (type.contains("wallet")) {
            return PaymentMethod.VODAFONE_CASH;
        }
        return PaymentMethod.CARD;
    }
}
