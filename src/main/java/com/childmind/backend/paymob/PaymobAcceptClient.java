package com.childmind.backend.paymob;

import com.childmind.backend.config.PaymobProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Calls Paymob Accept REST API (Egypt): auth token → order → payment key.
 */
@Component
public class PaymobAcceptClient {

    private final RestClient restClient;
    private final PaymobProperties props;
    private final ObjectMapper objectMapper;

    public PaymobAcceptClient(@Qualifier("paymobRestClient") RestClient paymobRestClient,
                              PaymobProperties props,
                              ObjectMapper objectMapper) {
        this.restClient = paymobRestClient;
        this.props = props;
        this.objectMapper = objectMapper;
    }

    public String authenticate() {
        Map<String, String> body = Map.of("api_key", props.getApiKey());
        JsonNode root = postJson("/auth/tokens", body);
        return root.path("token").asText(null);
    }

    /**
     * Registers an order; returns Paymob order id (integer).
     */
    public int createOrder(String authToken, BigDecimal amountEgp, String merchantOrderId) {
        int amountCents = amountEgp.multiply(BigDecimal.valueOf(100)).setScale(0, RoundingMode.HALF_UP).intValueExact();
        Map<String, Object> body = new HashMap<>();
        body.put("auth_token", authToken);
        body.put("delivery_needed", "false");
        body.put("amount_cents", amountCents);
        body.put("currency", "EGP");
        body.put("merchant_order_id", merchantOrderId);
        body.put("items", List.of());

        JsonNode root = postJson("/ecommerce/orders", body);
        return root.path("id").asInt(0);
    }

    /**
     * Returns payment key token for iframe / mobile SDK.
     */
    public String createPaymentKey(String authToken, int orderId, BigDecimal amountEgp,
                                   Map<String, Object> billingData, int integrationId) {
        int amountCents = amountEgp.multiply(BigDecimal.valueOf(100)).setScale(0, RoundingMode.HALF_UP).intValueExact();
        Map<String, Object> body = new HashMap<>();
        body.put("auth_token", authToken);
        body.put("amount_cents", amountCents);
        body.put("expiration", 3600);
        body.put("order_id", orderId);
        body.put("billing_data", billingData);
        body.put("currency", "EGP");
        body.put("integration_id", integrationId);

        JsonNode root = postJson("/acceptance/payment_keys", body);
        return root.path("token").asText(null);
    }

    public String buildIframeUrl(String paymentKey) {
        return String.format(
                "https://accept.paymob.com/api/acceptance/iframes/%d?payment_token=%s",
                props.getIframeId(),
                java.net.URLEncoder.encode(paymentKey, java.nio.charset.StandardCharsets.UTF_8));
    }

    private JsonNode postJson(String path, Object body) {
        try {
            String response = restClient.post()
                    .uri(path)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(objectMapper.writeValueAsString(body))
                    .retrieve()
                    .body(String.class);
            return objectMapper.readTree(response);
        } catch (Exception e) {
            throw new PaymobApiException("Paymob request failed: " + path, e);
        }
    }

    public static class PaymobApiException extends RuntimeException {
        public PaymobApiException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
