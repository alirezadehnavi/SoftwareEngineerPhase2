package org.example.model;

import java.time.LocalDateTime;

/** One payment try for an order (the card number is not stored). */
public class Payment {

    private final String id;
    private final String orderId;
    private final Money amount;
    private PaymentStatus status;
    private String trackingCode;
    private String failureReason;
    private final LocalDateTime createdAt;

    public Payment(String id, String orderId, Money amount) {
        this.id = id;
        this.orderId = orderId;
        this.amount = amount;
        this.status = PaymentStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public String getOrderId() {
        return orderId;
    }

    public Money getAmount() {
        return amount;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public String getTrackingCode() {
        return trackingCode;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public boolean isSuccessful() {
        return status == PaymentStatus.SUCCESSFUL;
    }

    public void markSuccessful(String gatewayTrackingCode) {
        checkPending();
        this.trackingCode = gatewayTrackingCode;
        this.status = PaymentStatus.SUCCESSFUL;
    }

    public void markFailed(String reason) {
        checkPending();
        this.failureReason = reason;
        this.status = PaymentStatus.FAILED;
    }

    private void checkPending() {
        if (status != PaymentStatus.PENDING) {
            throw new ShopException("This payment is already finished.");
        }
    }
}
