package com.childmind.backend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "paymob")
public class PaymobProperties {

    /** Set false to skip wiring Paymob (e.g. local dev without keys). */
    private boolean enabled = false;

    private String apiKey = "";
    /** Dashboard "HMAC Secret" (not the API key). */
    private String hmacSecret = "";
    private String baseUrl = "https://accept.paymob.com/api";

    /** Accept dashboard: integration id for card / online payment. */
    private int cardIntegrationId;
    /** Accept dashboard: integration id for mobile wallets (e.g. Vodafone Cash). */
    private int walletIntegrationId;

    /** Accept dashboard: iframe id used in the hosted payment page URL. */
    private int iframeId;

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public String getApiKey() { return apiKey; }
    public void setApiKey(String apiKey) { this.apiKey = apiKey; }
    public String getHmacSecret() { return hmacSecret; }
    public void setHmacSecret(String hmacSecret) { this.hmacSecret = hmacSecret; }
    public String getBaseUrl() { return baseUrl; }
    public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
    public int getCardIntegrationId() { return cardIntegrationId; }
    public void setCardIntegrationId(int cardIntegrationId) { this.cardIntegrationId = cardIntegrationId; }
    public int getWalletIntegrationId() { return walletIntegrationId; }
    public void setWalletIntegrationId(int walletIntegrationId) { this.walletIntegrationId = walletIntegrationId; }
    public int getIframeId() { return iframeId; }
    public void setIframeId(int iframeId) { this.iframeId = iframeId; }
}
