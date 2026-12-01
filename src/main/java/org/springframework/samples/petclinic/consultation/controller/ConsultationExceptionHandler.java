package org.springframework.samples.petclinic.consultation.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.samples.petclinic.consultation.exception.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.util.stream.Collectors;

@RestControllerAdvice
public class ConsultationExceptionHandler {

    @ExceptionHandler(PetNotFoundException.class)
    public ProblemDetail handlePetNotFound(PetNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Pet Not Found");
        problem.setType(URI.create("https://petclinic.example.com/errors/pet-not-found"));
        return problem;
    }

    @ExceptionHandler(VetNotFoundException.class)
    public ProblemDetail handleVetNotFound(VetNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Vet Not Found");
        problem.setType(URI.create("https://petclinic.example.com/errors/vet-not-found"));
        return problem;
    }

    @ExceptionHandler(PetOwnershipException.class)
    public ProblemDetail handlePetOwnership(PetOwnershipException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, ex.getMessage());
        problem.setTitle("Pet Ownership Violation");
        problem.setType(URI.create("https://petclinic.example.com/errors/ownership-violation"));
        return problem;
    }

    @ExceptionHandler(InvalidSeverityException.class)
    public ProblemDetail handleInvalidSeverity(InvalidSeverityException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problem.setTitle("Invalid Severity");
        problem.setType(URI.create("https://petclinic.example.com/errors/invalid-severity"));
        return problem;
    }

    @ExceptionHandler(TimeSlotUnavailableException.class)
    public ProblemDetail handleTimeSlotUnavailable(TimeSlotUnavailableException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problem.setTitle("Time Slot Unavailable");
        problem.setType(URI.create("https://petclinic.example.com/errors/slot-unavailable"));
        return problem;
    }

    @ExceptionHandler(InvalidTimeRangeException.class)
    public ProblemDetail handleInvalidTimeRange(InvalidTimeRangeException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problem.setTitle("Invalid Time Range");
        problem.setType(URI.create("https://petclinic.example.com/errors/invalid-time-range"));
        return problem;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidationErrors(MethodArgumentNotValidException ex) {
        String errors = ex.getBindingResult().getFieldErrors().stream()
            .map(error -> error.getField() + ": " + error.getDefaultMessage())
            .collect(Collectors.joining(", "));

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, errors);
        problem.setTitle("Validation Failed");
        problem.setType(URI.create("https://petclinic.example.com/errors/validation-failed"));
        return problem;
    }
}
