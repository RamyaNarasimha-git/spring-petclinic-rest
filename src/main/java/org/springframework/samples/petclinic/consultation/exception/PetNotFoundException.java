package org.springframework.samples.petclinic.consultation.exception;

public class PetNotFoundException extends RuntimeException {
    public PetNotFoundException(Integer petId) {
        super("Pet not found with ID: " + petId);
    }
}
