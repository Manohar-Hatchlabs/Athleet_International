package com.athleet.core.storage.domain;

/** Why a file was uploaded. Each purpose gets its own key prefix; later ones (logo, post media) are added here. */
public enum FilePurpose {
    ATTENDANCE_SELFIE("attendance-selfie"),
    POST_MEDIA("post-media"),
    EXPENSE_RECEIPT("expense-receipt"),
    DRILL_MEDIA("drill-media");

    private final String keyPrefix;

    FilePurpose(String keyPrefix) {
        this.keyPrefix = keyPrefix;
    }

    public String keyPrefix() {
        return keyPrefix;
    }
}
