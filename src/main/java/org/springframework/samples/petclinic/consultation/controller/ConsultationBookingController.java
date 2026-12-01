package org.springframework.samples.petclinic.consultation.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.samples.petclinic.consultation.dto.ConsultationConfirmation;
import org.springframework.samples.petclinic.consultation.dto.CreateConsultationRequest;
import org.springframework.samples.petclinic.consultation.service.ConsultationBookingService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/consultations")
@Tag(name = "Consultation Bookings", description = "Emergency video consultation booking API")
public class ConsultationBookingController {

    private final ConsultationBookingService bookingService;

    public ConsultationBookingController(ConsultationBookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    @Operation(summary = "Create emergency video consultation booking",
               description = "Books an emergency video consultation with triage and atomic overbooking prevention")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Booking created successfully",
                     content = @Content(schema = @Schema(implementation = ConsultationConfirmation.class))),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "404", description = "Pet or Vet not found"),
        @ApiResponse(responseCode = "409", description = "Time slot unavailable")
    })
    public ResponseEntity<ConsultationConfirmation> createBooking(
            @Valid @RequestBody CreateConsultationRequest request,
            @RequestHeader("X-Owner-Id") Integer authenticatedOwnerId) {

        ConsultationConfirmation confirmation = bookingService.createBooking(request, authenticatedOwnerId);
        return ResponseEntity.status(HttpStatus.CREATED).body(confirmation);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get consultation booking by ID",
               description = "Retrieves a consultation booking for the authenticated owner")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Booking found",
                     content = @Content(schema = @Schema(implementation = ConsultationConfirmation.class))),
        @ApiResponse(responseCode = "404", description = "Booking not found or access denied")
    })
    public ResponseEntity<ConsultationConfirmation> getBooking(
            @PathVariable Integer id,
            @RequestHeader("X-Owner-Id") Integer authenticatedOwnerId) {

        ConsultationConfirmation confirmation = bookingService.getBookingById(id, authenticatedOwnerId);
        return ResponseEntity.ok(confirmation);
    }
}
