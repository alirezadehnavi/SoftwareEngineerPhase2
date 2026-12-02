package org.example.cli;

import java.util.List;
import java.util.Locale;

import org.example.model.Category;
import org.example.model.Money;
import org.example.model.Product;
import org.example.model.ProductFilter;
import org.example.model.Rating;
import org.example.model.Review;
import org.example.model.ShopException;
import org.example.model.SortOption;
import org.example.service.CategoryService;
import org.example.service.CurrentUserProvider;
import org.example.service.ProductCatalogService;
import org.example.service.ReviewService;

/** Browsing products, reviews and ratings. */
public class ProductMenu {

    private final ConsoleIO io;
    private final ProductCatalogService productCatalogService;
    private final CategoryService categoryService;
    private final ReviewService reviewService;
    private final CurrentUserProvider currentUserProvider;

    public ProductMenu(ConsoleIO io, ProductCatalogService productCatalogService,
            CategoryService categoryService, ReviewService reviewService,
            CurrentUserProvider currentUserProvider) {
        this.io = io;
        this.productCatalogService = productCatalogService;
        this.categoryService = categoryService;
        this.reviewService = reviewService;
        this.currentUserProvider = currentUserProvider;
    }

    public void show() {
        io.printTitle("Products");
        io.printLine("1. All products");
        io.printLine("2. Product details");
        io.printLine("3. Search");
        io.printLine("4. Filter");
        io.printLine("5. Categories");
        io.printLine("6. Products of a category");
        io.printLine("7. Write a review");
        io.printLine("8. Rate a product");
        io.printLine("0. Back");
        switch (io.readLine("> ")) {
            case "1" -> listProducts();
            case "2" -> viewProductDetails();
            case "3" -> searchProducts();
            case "4" -> filterProducts();
            case "5" -> viewCategories();
            case "6" -> viewCategoryProducts();
            case "7" -> addReview();
            case "8" -> rateProduct();
            default -> {
                // back to main menu
            }
        }
    }

    public void listProducts() {
        showSorted(productCatalogService.getActiveProducts());
    }

    public void viewProductDetails() {
        Product product = productCatalogService.findActiveProduct(io.readId("Product id: "));
        io.printTitle(product.getName());
        io.printLine("Description: " + product.getDetails().description());
        io.printLine("Brand:       " + product.getDetails().brand());
        io.printLine("Category:    " + product.getCategory().getName());
        io.printLine("Price:       " + product.getPrice());
        io.printLine("In stock:    " + product.getStock());
        List<String> images = product.getImageUrls();
        io.printLine("Images:      " + (images.isEmpty() ? "-" : String.join(", ", images)));
        int votes = product.getRatingCount();
        io.printLine(String.format(Locale.ROOT, "Rating:      %.1f / 5 (%d %s)",
                product.getAverageRating(), votes, votes == 1 ? "vote" : "votes"));
        if (!product.isAvailable()) {
            io.printLine("This product cannot be bought right now.");
        }
        printReviews(reviewService.getReviews(product.getId()));
    }

    public void searchProducts() {
        String keyword = io.readLine("Search for: ");
        List<Product> result = productCatalogService.search(keyword);
        if (result.isEmpty()) {
            io.printLine("No product found for \"" + keyword + "\".");
            return;
        }
        showSorted(result);
    }

    public void filterProducts() {
        io.printLine("Press Enter to skip a filter.");
        viewCategories();
        String categoryId = emptyToNull(io.readId("Category id: "));
        Long minPrice = io.readOptionalLong("Min price: ");
        Long maxPrice = io.readOptionalLong("Max price: ");
        String brand = emptyToNull(io.readLine("Brand: "));
        Long minRating = io.readOptionalLong("Min rating (1-5): ");
        boolean onlyAvailable = io.readYesNo("Only products in stock?");

        ProductFilter filter = new ProductFilter(categoryId, toMoney(minPrice),
                toMoney(maxPrice), brand, toRating(minRating), onlyAvailable);
        showSorted(productCatalogService.filter(filter));
    }

    public void viewCategories() {
        io.printLine("Categories:");
        for (Category category : categoryService.getActiveCategories()) {
            io.printLine("  " + category.getId() + " - " + category.getName());
        }
    }

    public void viewCategoryProducts() {
        viewCategories();
        String categoryId = io.readId("Category id: ");
        List<Product> result = productCatalogService.getProductsByCategory(categoryId);
        if (result.isEmpty()) {
            io.printLine("There is no product in this category.");
            return;
        }
        showSorted(result);
    }

    public void addReview() {
        String userId = currentUserProvider.getCurrentUser().getId();
        String productId = io.readId("Product id: ");
        String text = io.readLine("Your review: ");
        reviewService.addReview(userId, productId, text);
        io.printLine("Thanks, your review was saved.");
    }

    public void rateProduct() {
        String userId = currentUserProvider.getCurrentUser().getId();
        String productId = io.readId("Product id: ");
        int score = io.readInt("Score (1-5): ");
        reviewService.rateProduct(userId, productId, score);
        io.printLine("Thanks for rating.");
    }

    public void printProducts(List<Product> products) {
        if (products.isEmpty()) {
            io.printLine("  (no product)");
            return;
        }
        for (Product product : products) {
            io.printLine(String.format(Locale.ROOT, "  %-4s %-28s %18s  stock: %-4d rating: %.1f",
                    product.getId(), product.getName(), product.getPrice(),
                    product.getStock(), product.getAverageRating()));
        }
    }

    private void showSorted(List<Product> products) {
        SortOption option = readSortOption();
        printProducts(option == null ? products : productCatalogService.sort(products, option));
    }

    private SortOption readSortOption() {
        io.printLine("Sort by: 1.Cheapest 2.Most expensive 3.Newest 4.Most popular "
                + "5.Highest rated (Enter = no sort)");
        return switch (io.readLine("> ")) {
            case "1" -> SortOption.CHEAPEST;
            case "2" -> SortOption.MOST_EXPENSIVE;
            case "3" -> SortOption.NEWEST;
            case "4" -> SortOption.MOST_POPULAR;
            case "5" -> SortOption.HIGHEST_RATED;
            default -> null;
        };
    }

    private void printReviews(List<Review> reviews) {
        io.printLine("Reviews:");
        if (reviews.isEmpty()) {
            io.printLine("  (no review yet)");
        }
        for (Review review : reviews) {
            io.printLine("  " + review.getAuthorName() + ": " + review.getText());
        }
    }

    private static String emptyToNull(String text) {
        return text.isEmpty() ? null : text;
    }

    private static Money toMoney(Long amount) {
        return amount == null ? null : new Money(amount);
    }

    private static Rating toRating(Long score) {
        if (score == null) {
            return null;
        }
        if (score < Rating.MIN_SCORE || score > Rating.MAX_SCORE) {
            throw new ShopException("Rating must be between 1 and 5.");
        }
        return new Rating(score.intValue());
    }
}
