package com.airtribe.meditrack.entity;


public enum Specialization {
    GENERAL_PHYSICIAN("General Physician"),
    CARDIOLOGIST("Cardiologist"),
    DERMATOLOGIST("Dermatologist"),
    NEUROLOGIST("Neurologist"),
    ORTHOPEDIC("Orthopedic"),
    PEDIATRICIAN("Pediatrician"),
    PSYCHIATRIST("Psychiatrist"),
    ONCOLOGIST("Oncologist"),
    ENT("ENT Specialist"),
    GYNECOLOGIST("Gynecologist");

    private final String displayName;

    Specialization(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }

   
    public static Specialization fromString(String value) {
        for (Specialization s : values()) {
            if (s.name().equalsIgnoreCase(value) || s.displayName.equalsIgnoreCase(value)) {
                return s;
            }
        }
        return null;
    }
}
