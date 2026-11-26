package org.example.model;

/**
 * Card number for one payment. It is not saved in the shop, and only the
 * last 4 digits are shown.
 */
public record BankCard(String number) {

    private static final int CARD_LENGTH = 16;
    private static final int VISIBLE_DIGITS = 4;
    private static final int RADIX = 10;

    public BankCard {
        number = normalize(number);
        if (number.length() != CARD_LENGTH) {
            throw new ShopException("Card number must be 16 digits.");
        }
    }

    public String maskedNumber() {
        return "**** **** **** " + number.substring(CARD_LENGTH - VISIBLE_DIGITS);
    }

    @Override
    public String toString() {
        return maskedNumber();
    }

    // removes spaces/dashes and converts persian digits, "" for any other char
    private static String normalize(String text) {
        if (text == null) {
            return "";
        }
        StringBuilder digits = new StringBuilder();
        for (char ch : text.toCharArray()) {
            if (Character.isDigit(ch)) {
                digits.append(Character.forDigit(Character.digit(ch, RADIX), RADIX));
            } else if (ch != ' ' && ch != '-') {
                return "";
            }
        }
        return digits.toString();
    }
}
