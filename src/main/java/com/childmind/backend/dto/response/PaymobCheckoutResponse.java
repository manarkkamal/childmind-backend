package com.childmind.backend.dto.response;

/**
 * Client opens {@link #iframeUrl} in WebView / browser, or uses {@link #paymentToken} with Paymob mobile SDK.
 */
public class PaymobCheckoutResponse {

    private String iframeUrl;
    private String paymentToken;

    public String getIframeUrl() { return iframeUrl; }
    public void setIframeUrl(String iframeUrl) { this.iframeUrl = iframeUrl; }
    public String getPaymentToken() { return paymentToken; }
    public void setPaymentToken(String paymentToken) { this.paymentToken = paymentToken; }
}
