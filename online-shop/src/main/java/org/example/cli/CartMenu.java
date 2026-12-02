package org.example.cli;

import java.util.Locale;

import org.example.model.Cart;
import org.example.model.CartItem;
import org.example.service.CartService;
import org.example.service.CurrentUserProvider;

/** Shopping cart menu. */
public class CartMenu {

    private final ConsoleIO io;
    private final CartService cartService;
    private final CurrentUserProvider currentUserProvider;

    public CartMenu(ConsoleIO io, CartService cartService,
            CurrentUserProvider currentUserProvider) {
        this.io = io;
        this.cartService = cartService;
        this.currentUserProvider = currentUserProvider;
    }

    public void show() {
        viewCart();
        io.printLine("1. Add product");
        io.printLine("2. Change quantity");
        io.printLine("3. Remove product");
        io.printLine("4. Empty the cart");
        io.printLine("0. Back");
        switch (io.readLine("> ")) {
            case "1" -> addToCart();
            case "2" -> changeQuantity();
            case "3" -> removeItem();
            case "4" -> clearCart();
            default -> {
                // back to main menu
            }
        }
    }

    public void viewCart() {
        io.printTitle("My cart");
        printCart(cartService.getCart(currentUserId()));
    }

    public void addToCart() {
        String productId = io.readId("Product id: ");
        int quantity = io.readInt("Quantity: ");
        cartService.addToCart(currentUserId(), productId, quantity);
        io.printLine("Added to cart.");
    }

    public void changeQuantity() {
        String productId = io.readId("Product id: ");
        int quantity = io.readInt("New quantity: ");
        cartService.changeQuantity(currentUserId(), productId, quantity);
        io.printLine("Quantity changed.");
    }

    public void removeItem() {
        String productId = io.readId("Product id: ");
        cartService.removeFromCart(currentUserId(), productId);
        io.printLine("Removed from cart.");
    }

    public void clearCart() {
        if (io.readYesNo("Remove everything from the cart?")) {
            cartService.clearCart(currentUserId());
            io.printLine("Cart is empty now.");
        }
    }

    // also used in checkout
    public void printCart(Cart cart) {
        if (cart.isEmpty()) {
            io.printLine("  Your cart is empty.");
            return;
        }
        for (CartItem item : cart.getItems()) {
            io.printLine(String.format(Locale.ROOT, "  %-4s %-26s %s x %d = %s",
                    item.getProduct().getId(), item.getProduct().getName(),
                    item.getProduct().getPrice(), item.getQuantity().value(),
                    item.getSubtotal()));
        }
        io.printLine("  Items: " + cart.getItemCount());
        io.printLine("  Total price: " + cart.getTotalPrice());
    }

    private String currentUserId() {
        return currentUserProvider.getCurrentUser().getId();
    }
}
