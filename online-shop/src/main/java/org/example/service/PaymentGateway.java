package org.example.service;

import org.example.model.BankCard;
import org.example.model.Money;

/**
 * Bank side of a payment. PaymentService only knows this interface (DIP),
 * so a real gateway can replace the fake one later.
 */
public interface PaymentGateway {

    /**
     * REQUIRES: amount is not zero
     * EFFECTS: tries to take amount from the card. A declined card does not
     *     throw, it just gives an unsuccessful response.
     */
    GatewayResponse pay(String orderId, Money amount, BankCard card);
}
