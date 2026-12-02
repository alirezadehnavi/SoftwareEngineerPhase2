package org.example.model;

import java.util.Comparator;
import java.util.function.Function;

/**
 * Ways to sort a product list. Each option keeps its own rule, so a new option
 * is added here without changing the code that sorts (OCP).
 */
public enum SortOption {
    CHEAPEST(creationOrder -> byPrice()),
    MOST_EXPENSIVE(creationOrder -> byPrice().reversed()),
    // same createdAt is possible, then the creation order decides
    NEWEST(creationOrder -> Comparator.comparing(Product::getCreatedAt)
            .thenComparing(creationOrder)
            .reversed()),
    MOST_POPULAR(creationOrder -> Comparator.comparingInt(Product::getSoldCount).reversed()),
    HIGHEST_RATED(creationOrder ->
            Comparator.comparingDouble(Product::getAverageRating).reversed());

    private final Function<Comparator<Product>, Comparator<Product>> rule;

    SortOption(Function<Comparator<Product>, Comparator<Product>> rule) {
        this.rule = rule;
    }

    /** EFFECTS: returns the order of this option. creationOrder is only used for ties. */
    public Comparator<Product> comparator(Comparator<Product> creationOrder) {
        return rule.apply(creationOrder);
    }

    private static Comparator<Product> byPrice() {
        return Comparator.comparingLong(product -> product.getPrice().amount());
    }
}
