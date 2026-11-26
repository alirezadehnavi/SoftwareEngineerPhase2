package org.example.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** A product with its stock, reviews and ratings. */
public class Product {

    public static final int MAX_STOCK = 1_000_000;

    private final String id;
    private ProductDetails details;
    private Category category;
    private int stock;
    private int soldCount;
    private boolean active;
    private final LocalDateTime createdAt;
    private final List<String> imageUrls;
    private final List<Review> reviews;
    // userId -> rating, so one rating per user
    private final Map<String, Rating> ratings;

    public Product(String id, ProductDetails details, Category category, int stock) {
        if (category == null) {
            throw new ShopException("Product must have a category.");
        }
        if (stock < 0) {
            throw new ShopException("Stock cannot be negative.");
        }
        checkStockLimit(stock);
        this.id = id;
        this.details = details;
        this.category = category;
        this.stock = stock;
        this.soldCount = 0;
        this.active = true;
        this.createdAt = LocalDateTime.now();
        this.imageUrls = new ArrayList<>();
        this.reviews = new ArrayList<>();
        this.ratings = new HashMap<>();
    }

    public String getId() {
        return id;
    }

    public ProductDetails getDetails() {
        return details;
    }

    public String getName() {
        return details.name();
    }

    public Money getPrice() {
        return details.price();
    }

    public Category getCategory() {
        return category;
    }

    public int getStock() {
        return stock;
    }

    public int getSoldCount() {
        return soldCount;
    }

    public boolean isActive() {
        return active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<String> getImageUrls() {
        return List.copyOf(imageUrls);
    }

    public List<Review> getReviews() {
        return List.copyOf(reviews);
    }

    public boolean isAvailable() {
        return active && stock > 0;
    }

    public boolean hasEnoughStock(int quantity) {
        return stock >= quantity;
    }

    public void updateDetails(ProductDetails newDetails) {
        this.details = newDetails;
    }

    public void changeCategory(Category newCategory) {
        if (newCategory == null) {
            throw new ShopException("Product must have a category.");
        }
        this.category = newCategory;
    }

    public void addImage(String imageUrl) {
        if (imageUrl != null && !imageUrl.isBlank()) {
            imageUrls.add(imageUrl.trim());
        }
    }

    /**
     * MODIFIES: this
     * EFFECTS: adds amount to the stock. Throws ShopException if the stock
     *     would go over MAX_STOCK (then nothing changes).
     */
    public void increaseStock(int amount) {
        if (amount <= 0) {
            throw new ShopException("Amount must be positive.");
        }
        checkStockLimit((long) stock + amount);
        stock += amount;
    }

    /**
     * MODIFIES: this
     * EFFECTS: removes amount from the stock. Throws ShopException if there is
     *     not enough stock (then nothing changes).
     */
    public void decreaseStock(int amount) {
        if (amount <= 0) {
            throw new ShopException("Amount must be positive.");
        }
        if (amount > stock) {
            throw new ShopException("Not enough stock for " + getName()
                    + ". Available: " + stock);
        }
        stock -= amount;
    }

    public void recordSale(int quantity) {
        soldCount += quantity;
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    public void addReview(Review review) {
        reviews.add(review);
    }

    // if the user rated before, the old rating is replaced
    public void rate(String userId, Rating rating) {
        ratings.put(userId, rating);
    }

    public int getRatingCount() {
        return ratings.size();
    }

    // 0 when nobody has rated yet
    public double getAverageRating() {
        if (ratings.isEmpty()) {
            return 0;
        }
        int sum = 0;
        for (Rating rating : ratings.values()) {
            sum += rating.score();
        }
        return (double) sum / ratings.size();
    }

    private static void checkStockLimit(long newStock) {
        if (newStock > MAX_STOCK) {
            throw new ShopException(String.format(Locale.ROOT,
                    "Stock cannot be more than %,d.", MAX_STOCK));
        }
    }
}
