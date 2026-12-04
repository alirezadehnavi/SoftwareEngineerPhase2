package org.example.service;

import org.example.model.Cart;
import org.example.model.Product;
import org.example.model.Quantity;
import org.example.repository.Repository;

/** One cart per customer. Each method only uses the cart of the given user. */
public class CartService {

    private final Repository<Cart> cartRepository;
    private final ProductService productService;

    public CartService(Repository<Cart> cartRepository, ProductService productService) {
        this.cartRepository = cartRepository;
        this.productService = productService;
    }

    // the cart is made the first time the user needs it
    public Cart getCart(String userId) {
        return cartRepository.findById(userId).orElseGet(() -> createCart(userId));
    }

    public void addToCart(String userId, String productId, int quantity) {
        Product product = productService.findById(productId);
        Cart cart = getCart(userId);
        cart.addItem(product, new Quantity(quantity));
        cartRepository.save(cart);
    }

    public void changeQuantity(String userId, String productId, int quantity) {
        Cart cart = getCart(userId);
        cart.changeQuantity(productId, new Quantity(quantity));
        cartRepository.save(cart);
    }

    public void removeFromCart(String userId, String productId) {
        Cart cart = getCart(userId);
        cart.removeItem(productId);
        cartRepository.save(cart);
    }

    public void clearCart(String userId) {
        Cart cart = getCart(userId);
        cart.clear();
        cartRepository.save(cart);
    }

    private Cart createCart(String userId) {
        Cart cart = new Cart(userId);
        cartRepository.save(cart);
        return cart;
    }
}
