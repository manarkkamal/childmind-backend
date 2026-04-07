package com.childmind.backend.dto.request;

import com.childmind.backend.enums.PaymobChannel;
import jakarta.validation.constraints.NotNull;

public class PaymobCheckoutRequest {

    @NotNull(message = "Channel is required")
    private PaymobChannel channel;

    public PaymobChannel getChannel() { return channel; }
    public void setChannel(PaymobChannel channel) { this.channel = channel; }
}
