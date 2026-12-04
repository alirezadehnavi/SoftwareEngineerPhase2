package org.example.service;

import java.util.List;

import org.example.model.Product;
import org.example.model.Rating;
import org.example.model.Review;
import org.example.model.ShopException;
import org.example.model.User;

/** Reviews and ratings. Only buyers of a product can review or rate it. */
public class ReviewService {

    private final IdGenerator idGenerator;
    private final ProductService productService;
    private final OrderService orderService;
    private final UserService userService;

    public ReviewService(IdGenerator idGenerator, ProductService productService,
            OrderService orderService, UserService userService) {
        this.idGenerator = idGenerator;
        this.productService = productService;
        this.orderService = orderService;
        this.userService = userService;
    }

    public Review addReview(String userId, String productId, String text) {
        Product product = productService.findById(productId);
        requirePurchase(userId, productId);
        User author = userService.findById(userId);
        Review review = idGenerator.create("R",
                id -> new Review(id, userId, author.getDisplayName(), text));
        product.addReview(review);
        productService.saveProduct(product);
        return review;
    }

    public void rateProduct(String userId, String productId, int score) {
        Product product = productService.findById(productId);
        requirePurchase(userId, productId);
        product.rate(userId, new Rating(score));
        productService.saveProduct(product);
    }

    public List<Review> getReviews(String productId) {
        return productService.findById(productId).getReviews();
    }

    private void requirePurchase(String userId, String productId) {
        if (!orderService.hasPurchased(userId, productId)) {
            throw new ShopException("You can only review products you have bought.");
        }
    }
}
