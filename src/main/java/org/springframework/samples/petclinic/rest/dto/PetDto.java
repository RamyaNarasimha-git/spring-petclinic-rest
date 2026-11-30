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
import java.util.List;
import java.util.Objects;
import org.jspecify.annotations.Nullable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.samples.petclinic.rest.validation.PetAgeValidation;

/**
 * A pet.
 */
@Schema(name = "Pet", description = "A pet.")
@JsonTypeName("Pet")
public record PetDto(
    @NotNull
    @Pattern(regexp = "^[\\p{L}]+([ '-][\\p{L}]+){0,2}$")
    @Size(min = 1, max = 30)
    @Schema(name = "name", example = "Leo", description = "The name of the pet.",
        requiredMode = Schema.RequiredMode.REQUIRED)
    @JsonProperty("name")
    String name,

    @NotNull
    @Valid
    @PetAgeValidation
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Schema(name = "birthDate", example = "2010-09-07", description = "The date of birth of the pet.",
        requiredMode = Schema.RequiredMode.REQUIRED)
    @JsonProperty("birthDate")
    LocalDate birthDate,

    @NotNull
    @Valid
    @Schema(name = "type", requiredMode = Schema.RequiredMode.REQUIRED)
    @JsonProperty("type")
    PetTypeDto type,

    @Min(0)
    @Schema(name = "id", accessMode = Schema.AccessMode.READ_ONLY, example = "1",
        description = "The ID of the pet.", requiredMode = Schema.RequiredMode.REQUIRED)
    @JsonProperty("id")
    Integer id,

    @Nullable
    @Min(0)
    @Schema(name = "ownerId", accessMode = Schema.AccessMode.READ_ONLY, example = "1",
        description = "The ID of the pet's owner.", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    @JsonProperty("ownerId")
    Integer ownerId,

    @Valid
    @Schema(name = "visits", accessMode = Schema.AccessMode.READ_ONLY,
        description = "Vet visit bookings for this pet.", requiredMode = Schema.RequiredMode.REQUIRED)
    @JsonProperty("visits")
    List<@Valid VisitDto> visits
) {
    public PetDto {
        Objects.requireNonNull(name, "name must not be null");
        if (name.isEmpty() || name.length() > 30) {
            throw new IllegalArgumentException("name must contain 1 to 30 characters");
        }
        Objects.requireNonNull(birthDate, "birthDate must not be null");
        LocalDate today = LocalDate.now();
        if (birthDate.isAfter(today) || birthDate.isBefore(today.minusYears(50))) {
            throw new IllegalArgumentException("birthDate must be within the last 50 years");
        }
        Objects.requireNonNull(type, "type must not be null");
        if (id != null && id < 0) {
            throw new IllegalArgumentException("id must be non-negative");
        }
        if (ownerId != null && ownerId < 0) {
            throw new IllegalArgumentException("ownerId must be non-negative");
        }
        visits = visits == null ? List.of() : List.copyOf(visits);
    }
}
