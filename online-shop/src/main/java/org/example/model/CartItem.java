package org.example.model;

public class CartItem {

    private final Product product;
    private Quantity quantity;

    public CartItem(Product product, Quantity quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public Quantity getQuantity() {
        return quantity;
    }

    public void changeQuantity(Quantity newQuantity) {
        this.quantity = newQuantity;
    }

    // the price always comes from the product
    public Money getSubtotal() {
        return product.getPrice().multiply(quantity.value());
    }
}
