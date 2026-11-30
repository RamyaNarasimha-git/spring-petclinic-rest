package org.springframework.samples.petclinic.appointment;

public class AppointmentLimitExceededException extends RuntimeException {
	public AppointmentLimitExceededException(String message) {
		super(message);
	}
}
