package org.example.model;

import java.util.regex.Pattern;

/** Address info. An order keeps its own copy of it. */
public record AddressDetails(
        String title,
        String receiverName,
        PhoneNumber phone,
        String country,
        String city,
        String addressLine,
        String postalCode) {

    private static final Pattern POSTAL_CODE_PATTERN = Pattern.compile("^\\d{10}$");

    public AddressDetails {
        requireText(title, "Address title");
        requireText(receiverName, "Receiver name");
        requireText(country, "Country");
        requireText(city, "City");
        requireText(addressLine, "Address");
        if (phone == null) {
            throw new ShopException("Receiver phone is required.");
        }
        if (postalCode == null || !POSTAL_CODE_PATTERN.matcher(postalCode).matches()) {
            throw new ShopException("Postal code must be 10 digits.");
        }
    }

    private static void requireText(String text, String fieldName) {
        if (text == null || text.isBlank()) {
            throw new ShopException(fieldName + " cannot be empty.");
        }
    }

    @Override
    public String toString() {
        return title + ": " + country + ", " + city + ", " + addressLine
                + " (" + postalCode + ") - " + receiverName + " " + phone;
    }
}
