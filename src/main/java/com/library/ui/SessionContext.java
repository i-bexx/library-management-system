package com.library.ui;

import com.library.model.user.AbstractUser;

/**
 * Holds the currently authenticated user for the active desktop session.
 */
public class SessionContext {

    private AbstractUser currentUser;

    public AbstractUser getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(AbstractUser currentUser) {
        this.currentUser = currentUser;
    }

    public void clear() {
        this.currentUser = null;
    }
}
