package org.springframework.samples.petclinic.consultation.exception;

public class PetOwnershipException extends RuntimeException {
    public PetOwnershipException(Integer petId, Integer ownerId) {
        super("Pet " + petId + " does not belong to owner " + ownerId);
    }
}
