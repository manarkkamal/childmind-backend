package com.childmind.backend.service;

import com.childmind.backend.dto.request.PaymentRequest;
import com.childmind.backend.dto.response.PaymentResponse;
import com.childmind.backend.entity.Payment;
import com.childmind.backend.entity.Session;
import com.childmind.backend.enums.PaymentMethod;
import com.childmind.backend.enums.PaymentStatus;
import com.childmind.backend.enums.SessionStatus;
import com.childmind.backend.exception.ApiException;
import com.childmind.backend.repository.PaymentRepository;
import com.childmind.backend.repository.SessionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final SessionRepository sessionRepository;
    private final SessionExpiryService sessionExpiryService;

    public PaymentService(PaymentRepository paymentRepository,
                          SessionRepository sessionRepository,
                          SessionExpiryService sessionExpiryService) {
        this.paymentRepository = paymentRepository;
        this.sessionRepository = sessionRepository;
        this.sessionExpiryService = sessionExpiryService;
    }

    public PaymentResponse pay(UUID sessionId, PaymentRequest request, UUID payerUserId) {
        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ApiException("Session not found", HttpStatus.NOT_FOUND));

        if (!session.getParent().getId().equals(payerUserId)) {
            throw new ApiException("Forbidden", HttpStatus.FORBIDDEN);
        }

        return persistSuccessfulPayment(session, request.getTransactionId(), request.getPaymentMethod());
    }

    /**
     * Called from Paymob redirect after HMAC verification (no parent JWT on that request).
     */
    public void completePaymentFromPaymob(UUID sessionId, String transactionId, PaymentMethod method) {
        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ApiException("Session not found", HttpStatus.NOT_FOUND));
        if (paymentRepository.findBySessionId(sessionId).isPresent()) {
            return;
        }
        persistSuccessfulPayment(session, transactionId, method);
    }

    private PaymentResponse persistSuccessfulPayment(Session session, String transactionId, PaymentMethod method) {
        if (sessionExpiryService.deleteIfOverdue(session)) {
            throw new ApiException("Payment window has expired; booking was released", HttpStatus.GONE);
        }

        SessionStatus st = session.getStatus();
        if (st != SessionStatus.AWAITING_PAYMENT) {
            throw new ApiException(
                    "Payment is only allowed while the session is awaiting payment",
                    HttpStatus.BAD_REQUEST);
        }

        if (paymentRepository.findBySessionId(session.getId()).isPresent()) {
            throw new ApiException("Session already paid", HttpStatus.CONFLICT);
        }

        Payment payment = new Payment();
        payment.setSession(session);
        payment.setAmount(session.getSessionPrice());
        payment.setPaymentMethod(method);
        payment.setTransactionId(transactionId);
        payment.setStatus(PaymentStatus.COMPLETED);
        payment.setPaidAt(LocalDateTime.now());

        paymentRepository.save(payment);

        session.setStatus(SessionStatus.CONFIRMED);
        sessionRepository.save(session);

        return mapToResponse(payment);
    }

    public PaymentResponse getBySessionId(UUID sessionId, UUID requesterUserId) {
        Payment payment = paymentRepository.findBySessionId(sessionId)
                .orElseThrow(() -> new ApiException("Payment not found", HttpStatus.NOT_FOUND));
        if (!payment.getSession().getParent().getId().equals(requesterUserId)) {
            throw new ApiException("Forbidden", HttpStatus.FORBIDDEN);
        }
        return mapToResponse(payment);
    }

    private PaymentResponse mapToResponse(Payment payment) {
        PaymentResponse response = new PaymentResponse();
        response.setId(payment.getId());
        response.setSessionId(payment.getSession().getId());
        response.setAmount(payment.getAmount());
        response.setStatus(payment.getStatus());
        response.setPaymentMethod(payment.getPaymentMethod());
        response.setTransactionId(payment.getTransactionId());
        response.setPaidAt(payment.getPaidAt());
        response.setCreatedAt(payment.getCreatedAt());
        return response;
    }
}