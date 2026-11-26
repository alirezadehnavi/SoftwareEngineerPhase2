package org.example.model;

/** Filter for the product list. A null field means no filter on it. */
public record ProductFilter(String categoryId, Money minPrice, Money maxPrice,
        String brand, Rating minRating, boolean onlyAvailable) {

    public ProductFilter {
        if (minPrice != null && maxPrice != null && minPrice.isGreaterThan(maxPrice)) {
            throw new ShopException("Minimum price cannot be more than maximum price.");
        }
    }

    public boolean matches(Product product) {
        return matchesCategory(product)
                && matchesPrice(product)
                && matchesBrand(product)
                && matchesRating(product)
                && (!onlyAvailable || product.isAvailable());
    }

    private boolean matchesCategory(Product product) {
        return categoryId == null || product.getCategory().getId().equals(categoryId);
    }

    private boolean matchesPrice(Product product) {
        Money price = product.getPrice();
        boolean aboveMin = minPrice == null || !minPrice.isGreaterThan(price);
        boolean belowMax = maxPrice == null || !price.isGreaterThan(maxPrice);
        return aboveMin && belowMax;
    }

    private boolean matchesBrand(Product product) {
        return brand == null || product.getDetails().brand().equalsIgnoreCase(brand);
    }

    private boolean matchesRating(Product product) {
        return minRating == null || product.getAverageRating() >= minRating.score();
    }
}
