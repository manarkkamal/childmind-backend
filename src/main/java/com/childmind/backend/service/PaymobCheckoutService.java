package com.childmind.backend.service;

import com.childmind.backend.config.PaymobProperties;
import com.childmind.backend.dto.response.PaymobCheckoutResponse;
import com.childmind.backend.entity.Session;
import com.childmind.backend.entity.User;
import com.childmind.backend.enums.PaymobChannel;
import com.childmind.backend.enums.SessionStatus;
import com.childmind.backend.exception.ApiException;
import com.childmind.backend.paymob.PaymobAcceptClient;
import com.childmind.backend.repository.SessionRepository;
import com.childmind.backend.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class PaymobCheckoutService {

    private final PaymobProperties paymobProperties;
    private final PaymobAcceptClient paymobAcceptClient;
    private final SessionRepository sessionRepository;
    private final UserRepository userRepository;
    private final SessionExpiryService sessionExpiryService;

    public PaymobCheckoutService(PaymobProperties paymobProperties,
                                 PaymobAcceptClient paymobAcceptClient,
                                 SessionRepository sessionRepository,
                                 UserRepository userRepository,
                                 SessionExpiryService sessionExpiryService) {
        this.paymobProperties = paymobProperties;
        this.paymobAcceptClient = paymobAcceptClient;
        this.sessionRepository = sessionRepository;
        this.userRepository = userRepository;
        this.sessionExpiryService = sessionExpiryService;
    }

    public PaymobCheckoutResponse createCheckout(UUID sessionId, UUID parentUserId, PaymobChannel channel) {
        if (!paymobProperties.isEnabled()) {
            throw new ApiException("Paymob is not configured (paymob.enabled=false)", HttpStatus.SERVICE_UNAVAILABLE);
        }
        if (paymobProperties.getApiKey() == null || paymobProperties.getApiKey().isBlank()) {
            throw new ApiException("Paymob API key is missing", HttpStatus.SERVICE_UNAVAILABLE);
        }

        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ApiException("Session not found", HttpStatus.NOT_FOUND));

        if (!session.getParent().getId().equals(parentUserId)) {
            throw new ApiException("Forbidden", HttpStatus.FORBIDDEN);
        }

        if (sessionExpiryService.deleteIfOverdue(session)) {
            throw new ApiException("Payment window has expired; booking was released", HttpStatus.GONE);
        }

        if (session.getStatus() != SessionStatus.AWAITING_PAYMENT) {
            throw new ApiException("Session is not awaiting payment", HttpStatus.BAD_REQUEST);
        }

        User parent = userRepository.findById(parentUserId)
                .orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));

        String auth = paymobAcceptClient.authenticate();
        if (auth == null || auth.isBlank()) {
            throw new ApiException("Paymob authentication failed", HttpStatus.BAD_GATEWAY);
        }

        String merchantOrderId = session.getId().toString();
        int orderId = paymobAcceptClient.createOrder(auth, session.getSessionPrice(), merchantOrderId);
        if (orderId == 0) {
            throw new ApiException("Paymob order creation failed", HttpStatus.BAD_GATEWAY);
        }

        int integrationId = channel == PaymobChannel.WALLET
                ? paymobProperties.getWalletIntegrationId()
                : paymobProperties.getCardIntegrationId();

        Map<String, Object> billing = billingData(parent);
        String paymentKey = paymobAcceptClient.createPaymentKey(
                auth, orderId, session.getSessionPrice(), billing, integrationId);
        if (paymentKey == null || paymentKey.isBlank()) {
            throw new ApiException("Paymob payment key failed", HttpStatus.BAD_GATEWAY);
        }

        PaymobCheckoutResponse res = new PaymobCheckoutResponse();
        res.setPaymentToken(paymentKey);
        res.setIframeUrl(paymobAcceptClient.buildIframeUrl(paymentKey));
        return res;
    }

    private static Map<String, Object> billingData(User parent) {
        String full = parent.getFullName() != null ? parent.getFullName().trim() : "Customer";
        String first;
        String last;
        int sp = full.indexOf(' ');
        if (sp > 0) {
            first = full.substring(0, sp);
            last = full.substring(sp + 1);
        } else {
            first = full;
            last = full;
        }
        String phone = parent.getPhoneNumber() != null && !parent.getPhoneNumber().isBlank()
                ? parent.getPhoneNumber()
                : "01000000000";

        Map<String, Object> b = new HashMap<>();
        b.put("apartment", "NA");
        b.put("email", parent.getEmail());
        b.put("floor", "NA");
        b.put("first_name", first);
        b.put("last_name", last);
        b.put("street", "NA");
        b.put("building", "NA");
        b.put("phone_number", phone);
        b.put("shipping_method", "PKG");
        b.put("postal_code", "11511");
        b.put("city", "Cairo");
        b.put("country", "EG");
        b.put("state", "NA");
        return b;
    }
}
