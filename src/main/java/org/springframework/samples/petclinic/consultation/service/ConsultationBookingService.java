package org.springframework.samples.petclinic.consultation.service;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.samples.petclinic.consultation.*;
import org.springframework.samples.petclinic.consultation.dto.ConsultationConfirmation;
import org.springframework.samples.petclinic.consultation.dto.CreateConsultationRequest;
import org.springframework.samples.petclinic.consultation.exception.*;
import org.springframework.samples.petclinic.consultation.repository.ConsultationBookingRepository;
import org.springframework.samples.petclinic.consultation.repository.VetTimeSlotRepository;
import org.springframework.samples.petclinic.owner.Owner;
import org.springframework.samples.petclinic.owner.Pet;
import org.springframework.samples.petclinic.owner.PetRepository;
import org.springframework.samples.petclinic.vet.Vet;
import org.springframework.samples.petclinic.vet.VetRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

@Service
public class ConsultationBookingService {

    private static final int SLOT_GRANULARITY_MINUTES = 15;

    private final ConsultationBookingRepository bookingRepository;
    private final VetTimeSlotRepository slotRepository;
    private final PetRepository petRepository;
    private final VetRepository vetRepository;

    public ConsultationBookingService(
            ConsultationBookingRepository bookingRepository,
            VetTimeSlotRepository slotRepository,
            PetRepository petRepository,
            VetRepository vetRepository) {
        this.bookingRepository = bookingRepository;
        this.slotRepository = slotRepository;
        this.petRepository = petRepository;
        this.vetRepository = vetRepository;
    }

    @Transactional
    public ConsultationConfirmation createBooking(CreateConsultationRequest request, Integer authenticatedOwnerId) {

        SymptomSeverity severity = SymptomSeverity.fromString(request.severity());
        if (severity == null) {
            throw new InvalidSeverityException(request.severity());
        }

        Pet pet = petRepository.findById(request.petId())
            .orElseThrow(() -> new PetNotFoundException(request.petId()));

        Owner owner = pet.getOwner();
        if (owner == null || !owner.getId().equals(authenticatedOwnerId)) {
            throw new PetOwnershipException(request.petId(), authenticatedOwnerId);
        }

        Vet vet = vetRepository.findById(request.vetId())
            .orElseThrow(() -> new VetNotFoundException(request.vetId()));

        Instant startAtUtc;
        try {
            startAtUtc = Instant.parse(request.startTime());
        } catch (DateTimeParseException e) {
            throw new InvalidTimeRangeException("Invalid start time format: " + request.startTime());
        }

        if (request.durationMinutes() <= 0) {
            throw new InvalidTimeRangeException("Duration must be positive");
        }

        Instant endAtUtc = startAtUtc.plus(Duration.ofMinutes(request.durationMinutes()));

        if (!endAtUtc.isAfter(startAtUtc)) {
            throw new InvalidTimeRangeException("End time must be after start time");
        }

        TriagePriority triagePriority = TriagePriority.computeFrom(severity);

        ConsultationBooking booking = new ConsultationBooking();
        booking.setPet(pet);
        booking.setVet(vet);
        booking.setStartAtUtc(startAtUtc);
        booking.setEndAtUtc(endAtUtc);
        booking.setDurationMinutes(request.durationMinutes());
        booking.setClientTimeZone(request.timeZone());
        booking.setModality(ConsultationModality.VIDEO);
        booking.setStatus(ConsultationStatus.REQUESTED);
        booking.setSymptomSeverity(severity);
        booking.setTriagePriority(triagePriority);
        booking.setSymptomNotes(request.symptomNotes());

        ConsultationBooking savedBooking = bookingRepository.save(booking);

        try {
            reserveTimeSlots(vet, startAtUtc, endAtUtc, savedBooking);
        } catch (DataIntegrityViolationException e) {
            throw new TimeSlotUnavailableException(vet.getId(), request.startTime());
        }

        savedBooking.setStatus(ConsultationStatus.CONFIRMED);
        savedBooking = bookingRepository.save(savedBooking);

        return mapToConfirmation(savedBooking);
    }

    private void reserveTimeSlots(Vet vet, Instant start, Instant end, ConsultationBooking booking) {
        List<VetTimeSlot> slots = new ArrayList<>();
        Instant current = start;

        while (current.isBefore(end)) {
            VetTimeSlot slot = new VetTimeSlot();
            slot.setVet(vet);
            slot.setModality(ConsultationModality.VIDEO);
            slot.setSlotStartAtUtc(current);
            slot.setBooking(booking);
            slots.add(slot);

            current = current.plus(Duration.ofMinutes(SLOT_GRANULARITY_MINUTES));
        }

        slotRepository.saveAll(slots);
    }

    private ConsultationConfirmation mapToConfirmation(ConsultationBooking booking) {
        Pet pet = booking.getPet();
        Vet vet = booking.getVet();

        return new ConsultationConfirmation(
            booking.getId(),
            pet.getId(),
            pet.getName(),
            vet.getId(),
            vet.getFirstName() + " " + vet.getLastName(),
            booking.getStartAtUtc().toString(),
            booking.getEndAtUtc().toString(),
            booking.getDurationMinutes(),
            booking.getModality().name(),
            booking.getStatus().name(),
            booking.getSymptomSeverity().name(),
            booking.getTriagePriority().name()
        );
    }

    @Transactional(readOnly = true)
    public ConsultationConfirmation getBookingById(Integer bookingId, Integer authenticatedOwnerId) {
        ConsultationBooking booking = bookingRepository.findByIdAndOwnerId(bookingId, authenticatedOwnerId)
            .orElseThrow(() -> new PetNotFoundException(bookingId));

        return mapToConfirmation(booking);
    }
}
