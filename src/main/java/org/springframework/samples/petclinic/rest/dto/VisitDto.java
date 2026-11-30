package org.springframework.samples.petclinic.rest.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeName;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.Objects;
import org.jspecify.annotations.Nullable;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * A booking for a vet visit.
 */
@Schema(name = "Visit", description = "A booking for a vet visit.")
@JsonTypeName("Visit")
public record VisitDto(
    @NotNull
    @Valid
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Schema(name = "date", example = "2013-01-01", description = "The date of the visit.",
        requiredMode = Schema.RequiredMode.REQUIRED)
    @JsonProperty("date")
    LocalDate date,

    @NotNull
    @Pattern(regexp = "[\\s\\S]*\\S[\\s\\S]*")
    @Size(min = 1, max = 255)
    @Schema(name = "description", example = "rabies shot", description = "The description for the visit.",
        requiredMode = Schema.RequiredMode.REQUIRED)
    @JsonProperty("description")
    String description,

    @Nullable
    @Min(0)
    @Schema(name = "id", accessMode = Schema.AccessMode.READ_ONLY, example = "1",
        description = "The ID of the visit.", requiredMode = Schema.RequiredMode.REQUIRED)
    @JsonProperty("id")
    Integer id,

    @NotNull
    @Min(0)
    @Schema(name = "petId", example = "1", description = "The ID of the pet.",
        requiredMode = Schema.RequiredMode.REQUIRED)
    @JsonProperty("petId")
    Integer petId
) {
    public VisitDto {
        Objects.requireNonNull(date, "date must not be null");
        Objects.requireNonNull(description, "description must not be null");
        if (description.isEmpty() || description.length() > 255) {
            throw new IllegalArgumentException("description must contain 1 to 255 characters");
        }
        if (id != null && id < 0) {
            throw new IllegalArgumentException("id must be non-negative");
        }
        Objects.requireNonNull(petId, "petId must not be null");
        if (petId < 0) {
            throw new IllegalArgumentException("petId must be non-negative");
        }
    }
}
