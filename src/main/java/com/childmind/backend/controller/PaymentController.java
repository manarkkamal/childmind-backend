package com.childmind.backend.controller;

import com.childmind.backend.dto.request.PaymobCheckoutRequest;
import com.childmind.backend.dto.request.PaymentRequest;
import com.childmind.backend.dto.response.PaymobCheckoutResponse;
import com.childmind.backend.dto.response.PaymentResponse;
import com.childmind.backend.security.CurrentUserService;
import com.childmind.backend.service.PaymobCheckoutService;
import com.childmind.backend.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final PaymobCheckoutService paymobCheckoutService;
    private final CurrentUserService currentUserService;

    public PaymentController(PaymentService paymentService,
                             PaymobCheckoutService paymobCheckoutService,
                             CurrentUserService currentUserService) {
        this.paymentService = paymentService;
        this.paymobCheckoutService = paymobCheckoutService;
        this.currentUserService = currentUserService;
    }

    @PostMapping("/paymob/checkout/{sessionId}")
    public ResponseEntity<PaymobCheckoutResponse> paymobCheckout(
            @PathVariable UUID sessionId,
            @Valid @RequestBody PaymobCheckoutRequest request) {
        return ResponseEntity.ok(paymobCheckoutService.createCheckout(
                sessionId, currentUserService.requireCurrentUser().getId(), request.getChannel()));
    }

    @PostMapping("/{sessionId}")
    public ResponseEntity<PaymentResponse> pay(
            @PathVariable UUID sessionId,
            @Valid @RequestBody PaymentRequest request) {
        return ResponseEntity.ok(paymentService.pay(
                sessionId, request, currentUserService.requireCurrentUser().getId()));
    }

    @GetMapping("/{sessionId}")
    public ResponseEntity<PaymentResponse> getBySessionId(
            @PathVariable UUID sessionId) {
        return ResponseEntity.ok(paymentService.getBySessionId(
                sessionId, currentUserService.requireCurrentUser().getId()));
    }
}