package org.example.model;

/** Error for a broken shop rule. The message is shown to the user. */
public class ShopException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ShopException(String message) {
        super(message);
    }
}
