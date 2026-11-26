package org.example.model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Shopping cart of one customer. */
public class Cart {

    private final String ownerId;
    // RI: every key equals the id of the product inside its item
    private final Map<String, CartItem> items;

    public Cart(String ownerId) {
        this.ownerId = ownerId;
        this.items = new LinkedHashMap<>();
    }

    public String getOwnerId() {
        return ownerId;
    }

    public List<CartItem> getItems() {
        return List.copyOf(items.values());
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public boolean containsProduct(String productId) {
        return items.containsKey(productId);
    }

    /**
     * REQUIRES: product and quantity are not null
     * MODIFIES: this
     * EFFECTS: adds the product to the cart, or adds to its quantity if it is
     *     already there. Throws ShopException if the product is not available
     *     or there is not enough stock.
     */
    public void addItem(Product product, Quantity quantity) {
        if (!product.isAvailable()) {
            throw new ShopException(product.getName() + " is not available.");
        }
        CartItem existing = items.get(product.getId());
        if (existing == null) {
            checkStock(product, quantity);
            items.put(product.getId(), new CartItem(product, quantity));
            return;
        }
        Quantity newQuantity = existing.getQuantity().plus(quantity);
        if (!product.hasEnoughStock(newQuantity.value())) {
            throw new ShopException("Only " + product.getStock() + " of " + product.getName()
                    + " is in stock and " + existing.getQuantity()
                    + " of it is already in your cart.");
        }
        existing.changeQuantity(newQuantity);
    }

    public void changeQuantity(String productId, Quantity newQuantity) {
        CartItem item = findItem(productId);
        checkStock(item.getProduct(), newQuantity);
        item.changeQuantity(newQuantity);
    }

    public void removeItem(String productId) {
        findItem(productId);
        items.remove(productId);
    }

    public void clear() {
        items.clear();
    }

    public CartItem findItem(String productId) {
        CartItem item = items.get(productId);
        if (item == null) {
            throw new ShopException("This product is not in your cart.");
        }
        return item;
    }

    public Money getTotalPrice() {
        Money total = Money.ZERO;
        for (CartItem item : items.values()) {
            total = total.add(item.getSubtotal());
        }
        return total;
    }

    public int getItemCount() {
        int count = 0;
        for (CartItem item : items.values()) {
            count += item.getQuantity().value();
        }
        return count;
    }

    private void checkStock(Product product, Quantity quantity) {
        if (!product.hasEnoughStock(quantity.value())) {
            throw new ShopException("Only " + product.getStock() + " of "
                    + product.getName() + " is in stock.");
        }
    }
}
