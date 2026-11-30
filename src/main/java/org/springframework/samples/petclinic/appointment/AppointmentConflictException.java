package org.springframework.samples.petclinic.appointment;

public class AppointmentConflictException extends RuntimeException {
	public AppointmentConflictException(String message) {
		super(message);
	}
}
