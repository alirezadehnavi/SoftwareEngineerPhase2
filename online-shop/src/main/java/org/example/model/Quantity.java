package org.example.model;

/** Number of items, at least 1. */
public record Quantity(int value) {

    public Quantity {
        if (value < 1) {
            throw new ShopException("Quantity must be at least 1.");
        }
    }

    public Quantity plus(Quantity other) {
        try {
            return new Quantity(Math.addExact(value, other.value));
        } catch (ArithmeticException e) {
            throw new ShopException("Quantity is too large.");
        }
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }
}
