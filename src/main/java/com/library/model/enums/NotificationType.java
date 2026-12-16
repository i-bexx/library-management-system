package com.library.model.enums;

public enum NotificationType {
    RESERVATION_READY("Rezervasyon Hazir"),
    OVERDUE("Gecikme Uyarisi"),
    LOAN_INFO("Odunc Bilgisi"),
    GENERAL("Genel");

    private final String displayName;

    NotificationType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
