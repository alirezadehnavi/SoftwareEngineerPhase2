package org.example.service;

import java.security.SecureRandom;
import java.util.Locale;

import org.example.model.BankCard;
import org.example.model.Money;

/** Fake gateway for this phase. Cards that start with 0000 are declined. */
public class FakePaymentGateway implements PaymentGateway {

    private static final String DECLINED_CARD_PREFIX = "0000";
    private static final int TRACKING_CODE_BOUND = 100_000_000;

    private final SecureRandom random = new SecureRandom();

    @Override
    public GatewayResponse pay(String orderId, Money amount, BankCard card) {
        if (card.number().startsWith(DECLINED_CARD_PREFIX)) {
            return new GatewayResponse(false, Money.ZERO, null, "Not enough balance on the card.");
        }
        String trackingCode = String.format(Locale.ROOT, "%08d",
                random.nextInt(TRACKING_CODE_BOUND));
        return new GatewayResponse(true, amount, trackingCode, "Payment done.");
    }
}
