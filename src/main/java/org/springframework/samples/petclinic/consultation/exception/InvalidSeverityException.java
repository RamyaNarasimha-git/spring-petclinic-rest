package org.springframework.samples.petclinic.consultation.exception;

public class InvalidSeverityException extends RuntimeException {
    public InvalidSeverityException(String severity) {
        super("Invalid severity value: " + severity + ". Allowed values: MILD, MODERATE, SEVERE");
    }
}
