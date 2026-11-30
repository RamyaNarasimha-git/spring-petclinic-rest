package org.springframework.samples.petclinic.appointment;

import java.util.List;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/owners/{ownerId}/pets/{petId}/appointments")
@Tag(name = "Appointments")
public class AppointmentController {

	private final AppointmentService appointmentService;

	public AppointmentController(AppointmentService appointmentService) {
		this.appointmentService = appointmentService;
	}

	@Operation(summary = "Book an emergency tele-consultation")
	@ApiResponse(responseCode = "201", description = "Created")
	@ApiResponse(responseCode = "400", description = "Validation error")
	@ApiResponse(responseCode = "404", description = "Pet not found / pet-owner mismatch")
	@ApiResponse(responseCode = "409", description = "Conflict")
	@PostMapping("/emergency")
	public ResponseEntity<EmergencyConsultationResponse> bookEmergency(@PathVariable Integer ownerId,
			@PathVariable Integer petId, @Valid @RequestBody EmergencyConsultationRequest request,
			UriComponentsBuilder uriBuilder) {

		EmergencyConsultationResponse resp = this.appointmentService.bookEmergency(ownerId, petId, request);
		return ResponseEntity.created(uriBuilder.path("/api/owners/{ownerId}/pets/{petId}/appointments/{id}")
				.build(ownerId, petId, resp.id())).body(resp);
	}

	@Operation(summary = "List appointments for a pet")
	@ApiResponse(responseCode = "200", description = "OK")
	@GetMapping
	public ResponseEntity<List<EmergencyConsultationResponse>> list(@PathVariable Integer ownerId,
			@PathVariable Integer petId, @ParameterObject UriComponentsBuilder unused) {
		return new ResponseEntity<>(this.appointmentService.listAppointments(ownerId, petId), HttpStatus.OK);
	}
}
