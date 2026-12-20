package com.immapa.management.enums;

public enum AspirationStatus {
    BARU_MASUK("Baru masuk"),
    SEDANG_DITINJAU("Sedang ditinjau"),
    SELESAI_DITINDAKLANJUTI("Selesai ditindaklanjuti");

    private final String label;

    AspirationStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
