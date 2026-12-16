package com.library.ui;

import com.library.model.user.AbstractUser;

/**
 * Aktif masaustu oturumundaki giris yapmis kullaniciyi tutar.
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
