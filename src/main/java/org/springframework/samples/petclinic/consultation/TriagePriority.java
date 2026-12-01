package org.springframework.samples.petclinic.consultation;

public enum TriagePriority {
    ROUTINE,
    URGENT,
    EMERGENCY;

    public static TriagePriority computeFrom(SymptomSeverity severity) {
        return switch (severity) {
            case SEVERE -> EMERGENCY;
            case MODERATE -> URGENT;
            case MILD -> ROUTINE;
        };
    }
}
