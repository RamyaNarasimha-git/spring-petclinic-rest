package org.springframework.samples.petclinic.consultation;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.samples.petclinic.owner.Pet;
import org.springframework.samples.petclinic.vet.Vet;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "consultation_bookings", indexes = {
    @Index(name = "idx_vet_start", columnList = "vet_id,start_at_utc"),
    @Index(name = "idx_pet_start", columnList = "pet_id,start_at_utc"),
    @Index(name = "idx_status_start", columnList = "status,start_at_utc"),
    @Index(name = "idx_triage_created", columnList = "triage_priority,created_at_utc")
})
public class ConsultationBooking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pet_id", nullable = false)
    private Pet pet;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vet_id")
    private Vet vet;

    @NotNull
    @Column(name = "start_at_utc", nullable = false)
    private Instant startAtUtc;

    @NotNull
    @Column(name = "end_at_utc", nullable = false)
    private Instant endAtUtc;

    @NotNull
    @Positive
    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes;

    @Column(name = "client_tz", length = 64)
    private String clientTimeZone;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ConsultationModality modality;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ConsultationStatus status;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "symptom_severity", nullable = false, length = 20)
    private SymptomSeverity symptomSeverity;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "triage_priority", nullable = false, length = 20)
    private TriagePriority triagePriority;

    @Column(name = "triage_score")
    private Integer triageScore;

    @Column(name = "symptom_notes", length = 2000)
    private String symptomNotes;

    @NotNull
    @Column(name = "created_at_utc", nullable = false, updatable = false)
    private Instant createdAtUtc;

    @Version
    @Column(name = "version")
    private Integer version;

    @PrePersist
    protected void onCreate() {
        if (this.createdAtUtc == null) {
            this.createdAtUtc = Instant.now();
        }
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Pet getPet() {
        return pet;
    }

    public void setPet(Pet pet) {
        this.pet = pet;
    }

    public Vet getVet() {
        return vet;
    }

    public void setVet(Vet vet) {
        this.vet = vet;
    }

    public Instant getStartAtUtc() {
        return startAtUtc;
    }

    public void setStartAtUtc(Instant startAtUtc) {
        this.startAtUtc = startAtUtc;
    }

    public Instant getEndAtUtc() {
        return endAtUtc;
    }

    public void setEndAtUtc(Instant endAtUtc) {
        this.endAtUtc = endAtUtc;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public String getClientTimeZone() {
        return clientTimeZone;
    }

    public void setClientTimeZone(String clientTimeZone) {
        this.clientTimeZone = clientTimeZone;
    }

    public ConsultationModality getModality() {
        return modality;
    }

    public void setModality(ConsultationModality modality) {
        this.modality = modality;
    }

    public ConsultationStatus getStatus() {
        return status;
    }

    public void setStatus(ConsultationStatus status) {
        this.status = status;
    }

    public SymptomSeverity getSymptomSeverity() {
        return symptomSeverity;
    }

    public void setSymptomSeverity(SymptomSeverity symptomSeverity) {
        this.symptomSeverity = symptomSeverity;
    }

    public TriagePriority getTriagePriority() {
        return triagePriority;
    }

    public void setTriagePriority(TriagePriority triagePriority) {
        this.triagePriority = triagePriority;
    }

    public Integer getTriageScore() {
        return triageScore;
    }

    public void setTriageScore(Integer triageScore) {
        this.triageScore = triageScore;
    }

    public String getSymptomNotes() {
        return symptomNotes;
    }

    public void setSymptomNotes(String symptomNotes) {
        this.symptomNotes = symptomNotes;
    }

    public Instant getCreatedAtUtc() {
        return createdAtUtc;
    }

    public void setCreatedAtUtc(Instant createdAtUtc) {
        this.createdAtUtc = createdAtUtc;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ConsultationBooking that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
