package org.springframework.samples.petclinic.consultation;

public enum SymptomSeverity {
    MILD,
    MODERATE,
    SEVERE;

    public static SymptomSeverity fromString(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim().toUpperCase();
        try {
            return SymptomSeverity.valueOf(normalized);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
