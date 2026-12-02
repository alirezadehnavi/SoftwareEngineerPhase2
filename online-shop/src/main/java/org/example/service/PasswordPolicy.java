package org.example.service;

import org.example.model.ShopException;

/** Rule for a valid password. Used when an account is made and when a password is reset. */
public final class PasswordPolicy {

    public static final int MIN_PASSWORD_LENGTH = 6;

    private PasswordPolicy() {
    }

    public static void check(String password) {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new ShopException("Password must have at least "
                    + MIN_PASSWORD_LENGTH + " characters.");
        }
    }
}
