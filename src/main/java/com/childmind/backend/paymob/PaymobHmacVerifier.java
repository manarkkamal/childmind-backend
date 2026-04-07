package com.childmind.backend.paymob;

import com.childmind.backend.config.PaymobProperties;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import java.util.HashMap;
import java.util.Map;

/**
 * Verifies Paymob transaction redirect callback {@code hmac} (GET query).
 * Field order follows Paymob Egypt "transaction response" docs; confirm in dashboard if verification fails.
 */
@Component
public class PaymobHmacVerifier {

    private final PaymobProperties props;

    /**
     * Concatenation order for response callback (exclude {@code hmac}).
     * @see <a href="https://docs.paymob.com/docs/hmac-calculation">Paymob HMAC</a>
     */
    private static final String[] RESPONSE_FIELD_ORDER = {
            "amount_cents",
            "created_at",
            "currency",
            "delivery_fees_cents",
            "error_occured",
            "has_parent_transaction",
            "id",
            "integration_id",
            "is_3d_secure",
            "is_auth",
            "is_capture",
            "is_refunded",
            "is_standalone_payment",
            "is_voided",
            "order",
            "owner",
            "pending",
            "source_data.pan",
            "source_data.sub_type",
            "source_data.type",
            "success",
            "txn_response_code"
    };

    public PaymobHmacVerifier(PaymobProperties props) {
        this.props = props;
    }

    public boolean isValidResponseHmac(Map<String, String> queryParams) {
        if (!props.isEnabled() || props.getHmacSecret() == null || props.getHmacSecret().isBlank()) {
            return false;
        }
        String received = queryParams.get("hmac");
        if (received == null || received.isBlank()) {
            return false;
        }
        String computed = computeResponseHmac(queryParams);
        return constantTimeEquals(received.toLowerCase(), computed.toLowerCase());
    }

    private String computeResponseHmac(Map<String, String> params) {
        StringBuilder concat = new StringBuilder();
        for (String key : RESPONSE_FIELD_ORDER) {
            String v = params.get(key);
            concat.append(v != null ? v : "");
        }
        try {
            Mac mac = Mac.getInstance("HmacSHA512");
            mac.init(new SecretKeySpec(props.getHmacSecret().getBytes(StandardCharsets.UTF_8), "HmacSHA512"));
            byte[] raw = mac.doFinal(concat.toString().getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(raw);
        } catch (Exception e) {
            throw new IllegalStateException("HMAC computation failed", e);
        }
    }

    private static boolean constantTimeEquals(String a, String b) {
        if (a.length() != b.length()) {
            return false;
        }
        int r = 0;
        for (int i = 0; i < a.length(); i++) {
            r |= a.charAt(i) ^ b.charAt(i);
        }
        return r == 0;
    }

    /** First value per key; keys must match Paymob query names (e.g. {@code source_data.type}). */
    public static Map<String, String> flattenQuery(Map<String, String[]> parameterMap) {
        Map<String, String> out = new HashMap<>();
        for (Map.Entry<String, String[]> e : parameterMap.entrySet()) {
            if (e.getValue() != null && e.getValue().length > 0) {
                out.put(e.getKey(), e.getValue()[0]);
            }
        }
        return out;
    }
}
