package org.springframework.samples.petclinic.appointment;

import java.util.Locale;
import java.util.regex.Pattern;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record EmergencyConsultationRequest(
		@NotNull java.time.Instant preferredStartUtc,
		@NotBlank String reason,
		@NotNull ConsultationChannel channel,
		@NotBlank String contactValue,
		String clientTimeZone) {

	private static final Pattern SIMPLE_EMAIL = Pattern
			.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
	private static final Pattern SIMPLE_PHONE = Pattern
			.compile("^[0-9+()\\-\\s]{7,20}$");

	public EmergencyConsultationRequest {
		if (channel == ConsultationChannel.VIDEO) {
			if (!SIMPLE_EMAIL.matcher(contactValue.trim().toLowerCase(Locale.ROOT)).matches()) {
				throw new IllegalArgumentException("contactValue must be a valid email for VIDEO consultations");
			}
		}
		if (channel == ConsultationChannel.PHONE) {
			if (!SIMPLE_PHONE.matcher(contactValue.trim()).matches()) {
				throw new IllegalArgumentException("contactValue must be a valid phone number for PHONE consultations");
			}
		}
	}
}
