package org.example.model;

/**
 * One line of an order. Name and price are copied when the order is placed.
 */
public record OrderItem(String productId, String productName, Money unitPrice,
        Quantity quantity) {

    public Money subtotal() {
        return unitPrice.multiply(quantity.value());
    }
}
