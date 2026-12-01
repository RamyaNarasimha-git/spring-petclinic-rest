package org.springframework.samples.petclinic.consultation.exception;

public class VetNotFoundException extends RuntimeException {
    public VetNotFoundException(Integer vetId) {
        super("Vet not found with ID: " + vetId);
    }
}
