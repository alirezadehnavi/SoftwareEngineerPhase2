package org.example.model;

import java.util.regex.Pattern;

/** Iranian mobile number like 09121234567. */
public record PhoneNumber(String value) {

    private static final Pattern MOBILE_PATTERN = Pattern.compile("^09\\d{9}$");

    public PhoneNumber {
        if (value == null || !MOBILE_PATTERN.matcher(value.trim()).matches()) {
            throw new ShopException("Phone number must be 11 digits and start with 09.");
        }
        value = value.trim();
    }

    /** Returns null for an empty text. */
    public static PhoneNumber parseOptional(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        return new PhoneNumber(text);
    }

    @Override
    public String toString() {
        return value;
    }
}
