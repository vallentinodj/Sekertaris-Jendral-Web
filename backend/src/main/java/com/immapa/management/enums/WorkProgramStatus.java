package com.immapa.management.enums;

public enum WorkProgramStatus {
    PERENCANAAN("Perencanaan"),
    BERJALAN("Berjalan"),
    SELESAI("Selesai"),
    DIBATALKAN("Dibatalkan");

    private final String label;

    WorkProgramStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
