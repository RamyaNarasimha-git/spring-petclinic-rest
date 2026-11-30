package org.springframework.samples.petclinic.appointment.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.samples.petclinic.appointment.AppointmentService;
import org.springframework.samples.petclinic.appointment.AppointmentStatus;
import org.springframework.samples.petclinic.appointment.AppointmentType;
import org.springframework.samples.petclinic.appointment.ConsultationChannel;
import org.springframework.samples.petclinic.appointment.EmergencyConsultationRequest;
import org.springframework.samples.petclinic.appointment.EmergencyConsultationResponse;
import org.springframework.samples.petclinic.appointment.PetOwnerMismatchException;
import org.springframework.samples.petclinic.appointment.ResourceNotFoundException;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;

@WebMvcTest
class AppointmentControllerMockMvcTests {

	@Autowired
	MockMvc mockMvc;

	@MockBean
	AppointmentService appointmentService;

	@Test
	void shouldBookEmergency() throws Exception {
		EmergencyConsultationResponse resp = new EmergencyConsultationResponse(42, 7, 3, 2, "Dr Vet",
				AppointmentType.TELE_EMERGENCY, AppointmentStatus.SCHEDULED, Instant.parse("2024-06-15T14:00:00Z"),
				Instant.parse("2024-06-15T14:30:00Z"), "reason", ConsultationChannel.VIDEO,
				"owner@example.com", "https://meet.petclinic.example/session/x", "x", "UTC",
				Instant.parse("2024-06-15T13:45:00Z"));

		when(this.appointmentService.bookEmergency(org.mockito.ArgumentMatchers.eq(3),
				org.mockito.ArgumentMatchers.eq(7), org.mockito.ArgumentMatchers.any(EmergencyConsultationRequest.class)))
				.thenReturn(resp);

		this.mockMvc.perform(post("/api/owners/3/pets/7/appointments/emergency")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{" +
						"\"preferredStartUtc\":\"2024-06-15T14:00:00Z\"," +
						"\"reason\":\"reason\"," +
						"\"channel\":\"VIDEO\"," +
						"\"contactValue\":\"owner@example.com\"" +
						"}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(42))
				.andExpect(jsonPath("$.meetingUrl").exists());
	}

	@Test
	void shouldReturn404OnMismatch() throws Exception {
		when(this.appointmentService.listAppointments(3, 7))
				.thenThrow(new PetOwnerMismatchException("Pet does not belong to the specified owner"));

		this.mockMvc.perform(get("/api/owners/3/pets/7/appointments"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404));
	}

	@Test
	void shouldReturn404OnNotFound() throws Exception {
		when(this.appointmentService.listAppointments(3, 7))
				.thenThrow(new ResourceNotFoundException("Pet not found"));

		this.mockMvc.perform(get("/api/owners/3/pets/7/appointments"))
				.andExpect(status().isNotFound());
	}
}
