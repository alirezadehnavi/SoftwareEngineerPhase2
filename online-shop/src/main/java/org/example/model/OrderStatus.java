package org.example.model;

/**
 * Status of an order. Each status knows which status an order must have before
 * the admin can set it, so a new status does not need a change in Order (OCP).
 */
public enum OrderStatus {
    PENDING_PAYMENT(null, false),
    // only a successful payment makes an order PAID
    PAID(null, true),
    SHIPPED(PAID, true),
    DELIVERED(SHIPPED, true),
    CANCELLED(PENDING_PAYMENT, false);

    private final OrderStatus requiredStatus;
    private final boolean paid;

    OrderStatus(OrderStatus requiredStatus, boolean paid) {
        this.requiredStatus = requiredStatus;
        this.paid = paid;
    }

    // false means the admin cannot set this status by hand
    public boolean canBeSetByAdmin() {
        return requiredStatus != null;
    }

    // the status an order must have before it can be changed to this one
    public OrderStatus getRequiredStatus() {
        return requiredStatus;
    }

    public boolean isPaid() {
        return paid;
    }
}
