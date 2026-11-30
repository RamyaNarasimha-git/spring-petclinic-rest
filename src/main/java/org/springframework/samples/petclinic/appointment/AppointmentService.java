package org.springframework.samples.petclinic.appointment;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.samples.petclinic.owner.Pet;
import org.springframework.samples.petclinic.owner.PetRepository;
import org.springframework.samples.petclinic.vet.Vet;
import org.springframework.samples.petclinic.vet.VetRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AppointmentService {

	static final Duration EMERGENCY_DURATION = Duration.ofMinutes(30);

	private final AppointmentRepository appointmentRepository;
	private final PetRepository petRepository;
	private final VetRepository vetRepository;

	public AppointmentService(AppointmentRepository appointmentRepository, PetRepository petRepository,
			VetRepository vetRepository) {
		this.appointmentRepository = appointmentRepository;
		this.petRepository = petRepository;
		this.vetRepository = vetRepository;
	}

	@Transactional
	public EmergencyConsultationResponse bookEmergency(Integer ownerId, Integer petId,
			EmergencyConsultationRequest request) {

		Pet pet = this.petRepository.findById(petId)
				.orElseThrow(() -> new ResourceNotFoundException("Pet not found"));
		if (!pet.getOwner().getId().equals(ownerId)) {
			throw new PetOwnerMismatchException("Pet does not belong to the specified owner");
		}

		if (this.appointmentRepository.countActiveByPetId(petId) >= 1) {
			throw new AppointmentLimitExceededException(
					"Pet already has an active consultation. Please complete or cancel it before booking another.");
		}

		Instant start = roundUpTo15Min(request.preferredStartUtc());
		Instant end = start.plus(EMERGENCY_DURATION);

		Vet vet = assignAvailableVet(start);
		if (vet == null) {
			throw new AppointmentConflictException("No available vet for the requested time slot");
		}

		Appointment appt = new Appointment();
		appt.setOwnerId(ownerId);
		appt.setPetId(petId);
		appt.setVet(vet);
		appt.setType(AppointmentType.TELE_EMERGENCY);
		appt.setStatus(AppointmentStatus.SCHEDULED);
		appt.setSlotStartUtc(start);
		appt.setSlotEndUtc(end);
		appt.setRequestedAtUtc(Instant.now());
		appt.setReason(request.reason());
		appt.setChannel(request.channel());
		appt.setContactValue(request.contactValue());
		appt.setClientTimeZone(request.clientTimeZone());

		if (request.channel() == ConsultationChannel.VIDEO) {
			String sessionId = UUID.randomUUID().toString();
			appt.setSessionId(sessionId);
			appt.setMeetingUrl("https://meet.petclinic.example/session/" + sessionId);
		}

		try {
			Appointment saved = this.appointmentRepository.save(appt);
			return toResponse(saved, true);
		}
		catch (DataIntegrityViolationException ex) {
			throw new AppointmentConflictException("Requested time slot is no longer available");
		}
	}

	@Transactional(readOnly = true)
	public List<EmergencyConsultationResponse> listAppointments(Integer ownerId, Integer petId) {
		return this.appointmentRepository.findByOwnerIdAndPetIdOrderBySlotStartUtcDesc(ownerId, petId).stream()
				.map(a -> toResponse(a, false))
				.toList();
	}

	private Vet assignAvailableVet(Instant start) {
		List<Vet> vets = this.vetRepository.findAll();
		for (Vet v : vets) {
			if (this.appointmentRepository.countConflicts(v.getId(), start) == 0) {
				return v;
			}
		}
		return null;
	}

	static Instant roundUpTo15Min(Instant instant) {
		Instant truncated = instant.truncatedTo(ChronoUnit.MINUTES);
		long minute = truncated.atOffset(java.time.ZoneOffset.UTC).getMinute();
		long mod = minute % 15;
		if (mod == 0 && !instant.isAfter(truncated)) {
			return truncated;
		}
		long add = (mod == 0) ? 15 : (15 - mod);
		return truncated.plus(add, ChronoUnit.MINUTES);
	}

	static EmergencyConsultationResponse toResponse(Appointment a, boolean includeSensitive) {
		String vetName = a.getVet() != null ? (a.getVet().getFirstName() + " " + a.getVet().getLastName()) : null;
		return new EmergencyConsultationResponse(
				a.getId(),
				a.getPetId(),
				a.getOwnerId(),
				a.getVet() != null ? a.getVet().getId() : null,
				vetName,
				a.getType(),
				a.getStatus(),
				a.getSlotStartUtc(),
				a.getSlotEndUtc(),
				a.getReason(),
				a.getChannel(),
				includeSensitive ? a.getContactValue() : EmergencyConsultationResponse.redactContact(a.getContactValue()),
				includeSensitive ? a.getMeetingUrl() : null,
				includeSensitive ? a.getSessionId() : null,
				a.getClientTimeZone(),
				a.getRequestedAtUtc());
	}
}
