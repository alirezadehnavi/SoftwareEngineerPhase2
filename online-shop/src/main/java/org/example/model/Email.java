package org.example.model;

import java.util.Locale;
import java.util.regex.Pattern;

public record Email(String value) {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    public Email {
        if (value == null || !EMAIL_PATTERN.matcher(value.trim()).matches()) {
            throw new ShopException("Email format is not valid.");
        }
        value = value.trim().toLowerCase(Locale.ROOT);
    }

    /** Returns null for an empty text. */
    public static Email parseOptional(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        return new Email(text);
    }

    @Override
    public String toString() {
        return value;
    }
}
