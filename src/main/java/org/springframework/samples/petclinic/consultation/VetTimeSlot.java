package org.springframework.samples.petclinic.consultation;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.springframework.samples.petclinic.vet.Vet;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "vet_time_slots", uniqueConstraints = {
    @UniqueConstraint(name = "uk_vet_modality_slot", columnNames = {"vet_id", "modality", "slot_start_at_utc"})
})
public class VetTimeSlot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vet_id", nullable = false)
    private Vet vet;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ConsultationModality modality;

    @NotNull
    @Column(name = "slot_start_at_utc", nullable = false)
    private Instant slotStartAtUtc;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    private ConsultationBooking booking;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Vet getVet() {
        return vet;
    }

    public void setVet(Vet vet) {
        this.vet = vet;
    }

    public ConsultationModality getModality() {
        return modality;
    }

    public void setModality(ConsultationModality modality) {
        this.modality = modality;
    }

    public Instant getSlotStartAtUtc() {
        return slotStartAtUtc;
    }

    public void setSlotStartAtUtc(Instant slotStartAtUtc) {
        this.slotStartAtUtc = slotStartAtUtc;
    }

    public ConsultationBooking getBooking() {
        return booking;
    }

    public void setBooking(ConsultationBooking booking) {
        this.booking = booking;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof VetTimeSlot that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
