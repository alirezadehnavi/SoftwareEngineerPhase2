package org.example.model;

import java.util.Locale;

/** Money in Toman. Never negative. */
public record Money(long amount) {

    public static final Money ZERO = new Money(0);

    public Money {
        if (amount < 0) {
            throw new ShopException("Price cannot be negative.");
        }
    }

    // exact math: a too large total is an error, not a wrong number
    public Money add(Money other) {
        try {
            return new Money(Math.addExact(amount, other.amount));
        } catch (ArithmeticException e) {
            throw new ShopException("Amount is too large.");
        }
    }

    public Money multiply(int times) {
        try {
            return new Money(Math.multiplyExact(amount, times));
        } catch (ArithmeticException e) {
            throw new ShopException("Amount is too large.");
        }
    }

    public boolean isGreaterThan(Money other) {
        return amount > other.amount;
    }

    public boolean isZero() {
        return amount == 0;
    }

    // Locale.ROOT so it is the same on every computer
    @Override
    public String toString() {
        return String.format(Locale.ROOT, "%,d Toman", amount);
    }
}
