package com.childmind.backend.enums;

public enum SessionStatus {
    /** Provisional row until payment; row is deleted if unpaid past {@code expiresAt} */
    AWAITING_PAYMENT,
    CONFIRMED,
    CANCELLED,
    COMPLETED
}