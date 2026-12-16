package com.library.model.enums;

public enum UserRole {
    MEMBER("Uye"),
    STAFF("Personel");

    private final String displayName;

    UserRole(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
