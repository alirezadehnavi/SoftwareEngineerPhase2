package org.example.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** A customer order. Items, address and total are fixed when it is created. */
public class Order {

    private final String id;
    private final String customerId;
    private final List<OrderItem> items;
    private final AddressDetails shippingAddress;
    private final Money totalPrice;
    private OrderStatus status;
    private final LocalDateTime createdAt;
    private final List<Payment> payments;

    /**
     * REQUIRES: items is not empty
     * EFFECTS: creates an order waiting for payment. The total is calculated
     *     from the items and can't change later.
     */
    public Order(String id, String customerId, List<OrderItem> items,
            AddressDetails shippingAddress) {
        if (items == null || items.isEmpty()) {
            throw new ShopException("Order must have at least one item.");
        }
        if (shippingAddress == null) {
            throw new ShopException("Shipping address is required.");
        }
        this.id = id;
        this.customerId = customerId;
        this.items = List.copyOf(items);
        this.shippingAddress = shippingAddress;
        this.totalPrice = calculateTotal(this.items);
        this.status = OrderStatus.PENDING_PAYMENT;
        this.createdAt = LocalDateTime.now();
        this.payments = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public String getCustomerId() {
        return customerId;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public AddressDetails getShippingAddress() {
        return shippingAddress;
    }

    public Money getTotalPrice() {
        return totalPrice;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<Payment> getPayments() {
        return List.copyOf(payments);
    }

    public boolean belongsTo(String userId) {
        return customerId.equals(userId);
    }

    public boolean isPayable() {
        return status == OrderStatus.PENDING_PAYMENT;
    }

    public boolean isPaid() {
        return status == OrderStatus.PAID
                || status == OrderStatus.SHIPPED
                || status == OrderStatus.DELIVERED;
    }

    public boolean containsProduct(String productId) {
        for (OrderItem item : items) {
            if (item.productId().equals(productId)) {
                return true;
            }
        }
        return false;
    }

    public void addPayment(Payment payment) {
        payments.add(payment);
    }

    public void markAsPaid() {
        if (!isPayable()) {
            throw new ShopException("This order cannot be paid.");
        }
        this.status = OrderStatus.PAID;
    }

    // status changes by the admin (PAID only comes from a payment)
    public void changeStatus(OrderStatus newStatus) {
        OrderStatus requiredStatus = switch (newStatus) {
            case SHIPPED -> OrderStatus.PAID;
            case DELIVERED -> OrderStatus.SHIPPED;
            case CANCELLED -> OrderStatus.PENDING_PAYMENT;
            default -> throw new ShopException("Status " + newStatus
                    + " cannot be set by hand.");
        };
        if (status != requiredStatus) {
            throw new ShopException("Order " + id + " is " + status + ". Only a "
                    + requiredStatus + " order can be changed to " + newStatus + ".");
        }
        this.status = newStatus;
    }

    private static Money calculateTotal(List<OrderItem> orderItems) {
        Money total = Money.ZERO;
        for (OrderItem item : orderItems) {
            total = total.add(item.subtotal());
        }
        return total;
    }
}
