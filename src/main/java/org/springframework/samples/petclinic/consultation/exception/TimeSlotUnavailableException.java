package org.springframework.samples.petclinic.consultation.exception;

public class TimeSlotUnavailableException extends RuntimeException {
    public TimeSlotUnavailableException(Integer vetId, String startTime) {
        super("Time slot unavailable for vet " + vetId + " at " + startTime);
    }
}
