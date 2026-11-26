package org.example.service;

import org.example.model.Money;

/** Answer from the payment gateway. */
public record GatewayResponse(boolean successful, Money paidAmount, String trackingCode,
        String message) {
}
