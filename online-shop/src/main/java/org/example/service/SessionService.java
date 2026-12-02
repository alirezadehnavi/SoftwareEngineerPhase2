package org.example.service;

import org.example.model.ShopException;
import org.example.model.User;

/** Keeps the user that is logged in. Login starts a session and logout ends it. */
public class SessionService implements CurrentUserProvider {

    private User currentUser;

    public void startSession(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null.");
        }
        currentUser = user;
    }

    public void logout() {
        currentUser = null;
    }

    @Override
    public boolean isLoggedIn() {
        return currentUser != null;
    }

    @Override
    public User getCurrentUser() {
        if (currentUser == null) {
            throw new ShopException("Please log in first.");
        }
        return currentUser;
    }
}
