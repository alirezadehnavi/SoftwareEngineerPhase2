package org.example.service;

import java.util.HashMap;
import java.util.Map;

import org.example.model.Cart;
import org.example.model.Product;
import org.example.model.Quantity;

/** One cart per customer. Each method only uses the cart of the given user. */
public class CartService {

    private final Map<String, Cart> carts = new HashMap<>();
    private final ProductService productService;

    public CartService(ProductService productService) {
        this.productService = productService;
    }

    public Cart getCart(String userId) {
        return carts.computeIfAbsent(userId, Cart::new);
    }

    public void addToCart(String userId, String productId, int quantity) {
        Product product = productService.findById(productId);
        getCart(userId).addItem(product, new Quantity(quantity));
    }

    public void changeQuantity(String userId, String productId, int quantity) {
        getCart(userId).changeQuantity(productId, new Quantity(quantity));
    }

    public void removeFromCart(String userId, String productId) {
        getCart(userId).removeItem(productId);
    }

    public void clearCart(String userId) {
        getCart(userId).clear();
    }
}
