package org.springframework.samples.petclinic.consultation.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.samples.petclinic.consultation.dto.ConsultationConfirmation;
import org.springframework.samples.petclinic.consultation.exception.*;
import org.springframework.samples.petclinic.consultation.service.ConsultationBookingService;
import org.springframework.test.web.servlet.MockMvc;

import java.util.stream.Stream;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.samples.petclinic.consultation.controller.ProblemDetailJsonAssert.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = ConsultationBookingController.class)
@Import(ConsultationExceptionHandler.class)
class ConsultationBookingControllerWebMvcTest {

    @Autowired MockMvc mockMvc;

    @MockBean ConsultationBookingService bookingService;

    static Stream<Arguments> createBookingValidationBadRequests() {
        return Stream.of(
            Arguments.of("missing petId",
                """
                {"vetId":2,"startTime":"2024-01-15T14:30:00Z","durationMinutes":30,"severity":"SEVERE","symptomNotes":"n","timeZone":"UTC"}
                """,
                "petId: Pet ID is required"
            ),
            Arguments.of("petId not positive",
                """
                {"petId":0,"vetId":2,"startTime":"2024-01-15T14:30:00Z","durationMinutes":30,"severity":"SEVERE","symptomNotes":"n","timeZone":"UTC"}
                """,
                "petId: Pet ID must be positive"
            ),
            Arguments.of("missing vetId",
                """
                {"petId":1,"startTime":"2024-01-15T14:30:00Z","durationMinutes":30,"severity":"SEVERE","symptomNotes":"n","timeZone":"UTC"}
                """,
                "vetId: Vet ID is required"
            ),
            Arguments.of("blank startTime",
                """
                {"petId":1,"vetId":2,"startTime":"  ","durationMinutes":30,"severity":"SEVERE","symptomNotes":"n","timeZone":"UTC"}
                """,
                "startTime: Start time is required"
            ),
            Arguments.of("missing durationMinutes",
                """
                {"petId":1,"vetId":2,"startTime":"2024-01-15T14:30:00Z","severity":"SEVERE","symptomNotes":"n","timeZone":"UTC"}
                """,
                "durationMinutes: Duration is required"
            ),
            Arguments.of("durationMinutes not positive",
                """
                {"petId":1,"vetId":2,"startTime":"2024-01-15T14:30:00Z","durationMinutes":0,"severity":"SEVERE","symptomNotes":"n","timeZone":"UTC"}
                """,
                "durationMinutes: Duration must be positive"
            ),
            Arguments.of("blank severity",
                """
                {"petId":1,"vetId":2,"startTime":"2024-01-15T14:30:00Z","durationMinutes":30,"severity":"   ","symptomNotes":"n","timeZone":"UTC"}
                """,
                "severity: Severity is required"
            ),
            Arguments.of("symptomNotes too long",
                """
                {"petId":1,"vetId":2,"startTime":"2024-01-15T14:30:00Z","durationMinutes":30,"severity":"SEVERE","symptomNotes":"%s","timeZone":"UTC"}
                """.formatted("a".repeat(2001)),
                "symptomNotes: Symptom notes must not exceed 2000 characters"
            )
        );
    }

    @DisplayName("POST /api/consultations - bean validation returns 400 ProblemDetail")
    @ParameterizedTest(name = "{0}")
    @MethodSource("createBookingValidationBadRequests")
    void createBooking_validationFailures_return400ProblemDetail(String caseName, String jsonBody, String expectedDetailFragment)
        throws Exception {

        mockMvc.perform(post("/api/consultations")
                .header("X-Owner-Id", 10)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonBody))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(problemDetail()
                .title("Validation Failed")
                .type("https://petclinic.example.com/errors/validation-failed")
                .detailContains(expectedDetailFragment));
    }

    @DisplayName("POST /api/consultations - missing X-Owner-Id header returns 400")
    @ParameterizedTest
    @ValueSource(strings = {
        """
        {"petId":1,"vetId":2,"startTime":"2024-01-15T14:30:00Z","durationMinutes":30,"severity":"SEVERE","symptomNotes":"n","timeZone":"UTC"}
        """
    })
    void createBooking_missingOwnerHeader_returns400(String jsonBody) throws Exception {
        mockMvc.perform(post("/api/consultations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonBody))
            .andExpect(status().isBadRequest());
    }

    static Stream<Arguments> createBookingExceptionMappings() {
        return Stream.of(
            Arguments.of("invalid severity -> 400",
                new InvalidSeverityException("EXTREME"),
                400,
                "Invalid Severity",
                "https://petclinic.example.com/errors/invalid-severity"
            ),
            Arguments.of("invalid time -> 400",
                new InvalidTimeRangeException("Invalid start time format: x"),
                400,
                "Invalid Time Range",
                "https://petclinic.example.com/errors/invalid-time-range"
            ),
            Arguments.of("pet not found -> 404",
                new PetNotFoundException(999),
                404,
                "Pet Not Found",
                "https://petclinic.example.com/errors/pet-not-found"
            ),
            Arguments.of("vet not found -> 404",
                new VetNotFoundException(888),
                404,
                "Vet Not Found",
                "https://petclinic.example.com/errors/vet-not-found"
            ),
            Arguments.of("ownership violation -> 403",
                new PetOwnershipException(1, 10),
                403,
                "Pet Ownership Violation",
                "https://petclinic.example.com/errors/ownership-violation"
            ),
            Arguments.of("slot unavailable -> 409",
                new TimeSlotUnavailableException(2, "2024-01-15T14:30:00Z"),
                409,
                "Time Slot Unavailable",
                "https://petclinic.example.com/errors/slot-unavailable"
            )
        );
    }

    @DisplayName("POST /api/consultations - service exceptions mapped to RFC7807 ProblemDetail")
    @ParameterizedTest(name = "{0}")
    @MethodSource("createBookingExceptionMappings")
    void createBooking_serviceExceptions_areMappedToProblemDetail(
        String caseName,
        RuntimeException ex,
        int expectedStatus,
        String expectedTitle,
        String expectedType
    ) throws Exception {

        given(bookingService.createBooking(any(), eq(10))).willThrow(ex);

        mockMvc.perform(post("/api/consultations")
                .header("X-Owner-Id", 10)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"petId":1,"vetId":2,"startTime":"2024-01-15T14:30:00Z","durationMinutes":30,"severity":"SEVERE","symptomNotes":"n","timeZone":"UTC"}
                    """))
            .andExpect(status().is(expectedStatus))
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(problemDetail()
                .title(expectedTitle)
                .type(expectedType)
                .detailContains(ex.getMessage()));
    }

    @DisplayName("POST /api/consultations - happy path returns 201 and confirmation payload")
    @ParameterizedTest
    @CsvSource({
        "1,Max,2,Dr. Smith,2024-01-15T14:30:00Z,2024-01-15T15:00:00Z,30,VIDEO,CONFIRMED,SEVERE,EMERGENCY"
    })
    void createBooking_happyPath_returns201AndBody(
        Integer petId,
        String petName,
        Integer vetId,
        String vetName,
        String start,
        String end,
        Integer duration,
        String modality,
        String status,
        String severity,
        String triagePriority
    ) throws Exception {

        ConsultationConfirmation confirmation = new ConsultationConfirmation(
            42, petId, petName, vetId, vetName, start, end, duration, modality, status, severity, triagePriority
        );

        given(bookingService.createBooking(any(), eq(10))).willReturn(confirmation);

        mockMvc.perform(post("/api/consultations")
                .header("X-Owner-Id", 10)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"petId":1,"vetId":2,"startTime":"2024-01-15T14:30:00Z","durationMinutes":30,"severity":"SEVERE","symptomNotes":"n","timeZone":"UTC"}
                    """))
            .andExpect(status().isCreated())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.bookingId").value(42))
            .andExpect(jsonPath("$.petId").value(petId))
            .andExpect(jsonPath("$.petName").value(petName))
            .andExpect(jsonPath("$.vetId").value(vetId))
            .andExpect(jsonPath("$.vetName").value(vetName))
            .andExpect(jsonPath("$.startTime").value(start))
            .andExpect(jsonPath("$.endTime").value(end))
            .andExpect(jsonPath("$.durationMinutes").value(duration))
            .andExpect(jsonPath("$.modality").value(modality))
            .andExpect(jsonPath("$.status").value(status))
            .andExpect(jsonPath("$.severity").value(severity))
            .andExpect(jsonPath("$.triagePriority").value(triagePriority));
    }

    @DisplayName("GET /api/consultations/{id} - happy path returns 200 and confirmation payload")
    @ParameterizedTest
    @ValueSource(ints = {42})
    void getBooking_happyPath_returns200AndBody(int bookingId) throws Exception {
        ConsultationConfirmation confirmation = new ConsultationConfirmation(
            bookingId, 1, "Max", 2, "Dr. Smith", "2024-01-15T14:30:00Z", "2024-01-15T15:00:00Z",
            30, "VIDEO", "CONFIRMED", "SEVERE", "EMERGENCY"
        );

        given(bookingService.getBookingById(eq(bookingId), eq(10))).willReturn(confirmation);

        mockMvc.perform(get("/api/consultations/{id}", bookingId)
                .header("X-Owner-Id", 10))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.bookingId").value(bookingId))
            .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    static Stream<Arguments> getBookingExceptionMappings() {
        return Stream.of(
            Arguments.of("not found or access denied -> 404",
                new PetNotFoundException(42),
                404,
                "Pet Not Found",
                "https://petclinic.example.com/errors/pet-not-found"
            )
        );
    }

    @DisplayName("GET /api/consultations/{id} - service exceptions mapped to ProblemDetail")
    @ParameterizedTest(name = "{0}")
    @MethodSource("getBookingExceptionMappings")
    void getBooking_serviceExceptions_areMappedToProblemDetail(
        String caseName,
        RuntimeException ex,
        int expectedStatus,
        String expectedTitle,
        String expectedType
    ) throws Exception {

        given(bookingService.getBookingById(eq(42), eq(10))).willThrow(ex);

        mockMvc.perform(get("/api/consultations/{id}", 42)
                .header("X-Owner-Id", 10))
            .andExpect(status().is(expectedStatus))
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(problemDetail()
                .title(expectedTitle)
                .type(expectedType)
                .detailContains(ex.getMessage()));
    }
}
