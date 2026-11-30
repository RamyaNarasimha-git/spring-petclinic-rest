package org.springframework.samples.petclinic.appointment;

import java.time.Instant;

public record EmergencyConsultationResponse(
		Integer id,
		Integer petId,
		Integer ownerId,
		Integer vetId,
		String vetName,
		AppointmentType type,
		AppointmentStatus status,
		Instant slotStartUtc,
		Instant slotEndUtc,
		String reason,
		ConsultationChannel channel,
		String contactValue,
		String meetingUrl,
		String sessionId,
		String clientTimeZone,
		Instant requestedAtUtc) {

	public static String redactContact(String contactValue) {
		if (contactValue == null) {
			return null;
		}
		if (contactValue.contains("@")) {
			int at = contactValue.indexOf('@');
			String left = contactValue.substring(0, at);
			String domain = contactValue.substring(at);
			String prefix = left.length() <= 2 ? left : left.substring(0, 2);
			return prefix + "***" + domain;
		}
		String digits = contactValue.replaceAll("[^0-9]", "");
		if (digits.length() >= 4) {
			return "***-" + digits.substring(digits.length() - 4);
		}
		return "***";
	}
}
