package org.example.service;

import org.example.model.User;

/** The only thing menus need from the session: who is logged in (ISP). */
public interface CurrentUserProvider {

    boolean isLoggedIn();

    /** EFFECTS: returns the logged in user, or throws ShopException if nobody is logged in. */
    User getCurrentUser();
}
