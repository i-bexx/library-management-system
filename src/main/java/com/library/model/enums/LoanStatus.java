package com.library.model.enums;

public enum LoanStatus {
    ACTIVE("Aktif"),
    RETURNED("Iade Edildi"),
    OVERDUE("Gecikmis");

    private final String displayName;

    LoanStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
