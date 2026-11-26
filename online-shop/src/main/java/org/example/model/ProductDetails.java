package org.example.model;

/** Product info that the admin enters. */
public record ProductDetails(String name, String description, Money price, String brand) {

    public static final Money MAX_PRICE = new Money(100_000_000_000L);

    public ProductDetails {
        if (name == null || name.isBlank()) {
            throw new ShopException("Product name cannot be empty.");
        }
        if (price == null) {
            throw new ShopException("Product price is required.");
        }
        if (price.isZero()) {
            throw new ShopException("Product price must be more than zero.");
        }
        if (price.isGreaterThan(MAX_PRICE)) {
            throw new ShopException("Product price cannot be more than " + MAX_PRICE + ".");
        }
        name = name.trim();
        description = description == null ? "" : description.trim();
        brand = brand == null ? "" : brand.trim();
    }
}
