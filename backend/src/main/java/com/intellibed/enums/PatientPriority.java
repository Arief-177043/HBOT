package com.intellibed.enums;

public enum PatientPriority {
    EMERGENCY(1),
    CRITICAL(2),
    ICU(3),
    CHILD(4),
    SENIOR_CITIZEN(5),
    NORMAL(6);

    private final int rank;

    PatientPriority(int rank) {
        this.rank = rank;
    }

    public int getRank() {
        return rank;
    }
}
