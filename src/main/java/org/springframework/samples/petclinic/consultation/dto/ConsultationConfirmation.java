package org.springframework.samples.petclinic.consultation.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Confirmation response for a consultation booking")
public record ConsultationConfirmation(

    @Schema(description = "Booking ID", example = "42")
    Integer bookingId,

    @Schema(description = "Pet ID", example = "1")
    Integer petId,

    @Schema(description = "Pet name", example = "Max")
    String petName,

    @Schema(description = "Vet ID", example = "2")
    Integer vetId,

    @Schema(description = "Vet name", example = "Dr. Smith")
    String vetName,

    @Schema(description = "Consultation start time (UTC)", example = "2024-01-15T14:30:00Z")
    String startTime,

    @Schema(description = "Consultation end time (UTC)", example = "2024-01-15T15:00:00Z")
    String endTime,

    @Schema(description = "Duration in minutes", example = "30")
    Integer durationMinutes,

    @Schema(description = "Consultation modality", example = "VIDEO")
    String modality,

    @Schema(description = "Booking status", example = "CONFIRMED")
    String status,

    @Schema(description = "Symptom severity", example = "SEVERE")
    String severity,

    @Schema(description = "Computed triage priority", example = "EMERGENCY")
    String triagePriority
) {}
