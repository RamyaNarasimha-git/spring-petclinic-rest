package org.springframework.samples.petclinic.appointment;

import java.net.URI;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class AppointmentExceptionHandler {

	@ExceptionHandler(MethodArgumentNotValidException.class)
	ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
		ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
		pd.setTitle("Validation failed");
		pd.setType(URI.create("https://petclinic.example/errors/validation"));
		pd.setDetail(ex.getMessage());
		return pd;
	}

	@ExceptionHandler(IllegalArgumentException.class)
	ProblemDetail handleIllegalArgument(IllegalArgumentException ex) {
		ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
		pd.setTitle("Invalid request");
		pd.setType(URI.create("https://petclinic.example/errors/invalid-request"));
		pd.setDetail(ex.getMessage());
		return pd;
	}

	@ExceptionHandler({ ResourceNotFoundException.class, PetOwnerMismatchException.class })
	ProblemDetail handleNotFound(RuntimeException ex) {
		ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.NOT_FOUND);
		pd.setTitle("Resource Not Found");
		pd.setType(URI.create("https://petclinic.example/errors/not-found"));
		pd.setDetail(ex.getMessage());
		return pd;
	}

	@ExceptionHandler({ AppointmentConflictException.class, AppointmentLimitExceededException.class })
	ProblemDetail handleConflict(RuntimeException ex) {
		ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.CONFLICT);
		pd.setTitle("Conflict");
		pd.setType(URI.create("https://petclinic.example/errors/conflict"));
		pd.setDetail(ex.getMessage());
		return pd;
	}
}
