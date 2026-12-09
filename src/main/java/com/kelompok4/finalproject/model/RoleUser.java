package com.kelompok4.finalproject.model;

public enum RoleUser {
    ADMIN("Admin"),
    PETUGAS("Petugas");

    private final String label;

    RoleUser(String label) { this.label = label; }

    public String getLabel() { return label; }

    public String toDb() { return label; }

    public static RoleUser fromDb(String nilai) {
        if (nilai == null) {
            return null;
        }
        for (RoleUser r : values()) {
            if (r.label.equalsIgnoreCase(nilai.trim())) {
                return r;
            }
        }
        throw new IllegalArgumentException("Role_User tidak dikenali: " + nilai);
    }

    @Override
    public String toString() { return label; }
}
