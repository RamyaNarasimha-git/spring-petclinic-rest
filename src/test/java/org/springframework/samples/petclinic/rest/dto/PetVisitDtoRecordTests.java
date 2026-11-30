package org.springframework.samples.petclinic.rest.dto;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class PetVisitDtoRecordTests {

    @Test
    void petRequiresFieldsAndValidBoundaries() {
        var type = new PetTypeDto();
        var today = LocalDate.now();

        assertThrows(NullPointerException.class,
            () -> new PetDto(null, today, type, 1, null, List.of()));
        assertThrows(NullPointerException.class,
            () -> new PetDto("Leo", null, type, 1, null, List.of()));
        assertThrows(NullPointerException.class,
            () -> new PetDto("Leo", today, null, 1, null, List.of()));
        assertThrows(IllegalArgumentException.class,
            () -> new PetDto("Leo", today, type, -1, null, List.of()));
        assertThrows(IllegalArgumentException.class,
            () -> new PetDto("Leo", today, type, 1, -1, List.of()));
        assertThrows(IllegalArgumentException.class,
            () -> new PetDto("Leo", today.plusDays(1), type, 1, null, List.of()));
        assertThrows(IllegalArgumentException.class,
            () -> new PetDto("Leo", today.minusYears(51), type, 1, null, List.of()));
    }

    @Test
    void visitRequiresFieldsAndValidBoundaries() {
        var today = LocalDate.now();

        assertThrows(NullPointerException.class, () -> new VisitDto(null, "exam", 1, 1));
        assertThrows(NullPointerException.class, () -> new VisitDto(today, null, 1, 1));
        assertThrows(NullPointerException.class, () -> new VisitDto(today, "exam", 1, null));
        assertThrows(IllegalArgumentException.class, () -> new VisitDto(today, "exam", -1, 1));
        assertThrows(IllegalArgumentException.class, () -> new VisitDto(today, "exam", 1, -1));
        assertThrows(IllegalArgumentException.class, () -> new VisitDto(today, "", 1, 1));
        assertThrows(IllegalArgumentException.class,
            () -> new VisitDto(today, "x".repeat(256), 1, 1));
    }
}
