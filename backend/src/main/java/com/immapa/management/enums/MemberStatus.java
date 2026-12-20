package com.immapa.management.enums;

public enum MemberStatus {
    AKTIF("Aktif"),
    MENGUNDURKAN_DIRI("Mengundurkan diri"),
    DIBERHENTIKAN("Diberhentikan"),
    BELUM_AKTIF("Belum aktif");

    private final String label;

    MemberStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
