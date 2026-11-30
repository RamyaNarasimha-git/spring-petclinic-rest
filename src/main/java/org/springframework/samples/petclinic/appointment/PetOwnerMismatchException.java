package org.springframework.samples.petclinic.appointment;

public class PetOwnerMismatchException extends RuntimeException {
	public PetOwnerMismatchException(String message) {
		super(message);
	}
}
