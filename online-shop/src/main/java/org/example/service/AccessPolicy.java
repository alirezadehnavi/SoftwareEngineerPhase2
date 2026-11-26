package org.example.service;

import org.example.model.ShopException;
import org.example.model.User;

/** Access checks used by the services. */
public final class AccessPolicy {

    private AccessPolicy() {
    }

    public static void requireAdmin(User user) {
        if (user == null || !user.isAdmin()) {
            throw new ShopException("Only admin can do this.");
        }
    }
}
