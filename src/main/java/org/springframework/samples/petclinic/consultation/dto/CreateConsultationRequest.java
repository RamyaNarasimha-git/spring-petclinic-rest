package org.springframework.samples.petclinic.consultation.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Schema(description = "Request to create an emergency video consultation booking")
public record CreateConsultationRequest(

    @NotNull(message = "Pet ID is required")
    @Positive(message = "Pet ID must be positive")
    @Schema(description = "ID of the pet requiring consultation", example = "1")
    Integer petId,

    @NotNull(message = "Vet ID is required")
    @Positive(message = "Vet ID must be positive")
    @Schema(description = "ID of the assigned veterinarian", example = "2")
    Integer vetId,

    @NotBlank(message = "Start time is required")
    @Schema(description = "Consultation start time in ISO-8601 format", example = "2024-01-15T14:30:00Z")
    String startTime,

    @NotNull(message = "Duration is required")
    @Positive(message = "Duration must be positive")
    @Schema(description = "Duration in minutes", example = "30")
    Integer durationMinutes,

    @NotBlank(message = "Severity is required")
    @Schema(description = "Symptom severity level", example = "SEVERE", allowableValues = {"MILD", "MODERATE", "SEVERE"})
    String severity,

    @Size(max = 2000, message = "Symptom notes must not exceed 2000 characters")
    @Schema(description = "Additional symptom details", example = "Pet is lethargic and refusing food")
    String symptomNotes,

    @Schema(description = "Client timezone (IANA format)", example = "America/New_York")
    String timeZone
) {}
