package com.library.model.enums;

public enum ReservationStatus {
    PENDING("Sirada Bekliyor"),
    READY("Teslim Almaya Hazir"),
    FULFILLED("Tamamlandi"),
    CANCELLED("Iptal Edildi"),
    EXPIRED("Suresi Doldu");

    private final String displayName;

    ReservationStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
