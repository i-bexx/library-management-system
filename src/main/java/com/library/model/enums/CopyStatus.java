package com.library.model.enums;

public enum CopyStatus {
    AVAILABLE("Rafta / Mevcut"),
    LOANED("Oduncte"),
    RESERVED("Rezerve"),
    DAMAGED("Hasarli"),
    LOST("Kayip");

    private final String displayName;

    CopyStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
