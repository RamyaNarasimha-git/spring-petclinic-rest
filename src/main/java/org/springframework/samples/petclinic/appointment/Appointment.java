package org.springframework.samples.petclinic.appointment;

import java.time.Instant;

import org.springframework.samples.petclinic.model.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "appointments",
		indexes = { @Index(name = "idx_appointments_pet", columnList = "pet_id"),
				@Index(name = "idx_appointments_owner", columnList = "owner_id"),
				@Index(name = "idx_appointments_vet_slot", columnList = "vet_id,slot_start_utc,status") },
		uniqueConstraints = { @UniqueConstraint(name = "uk_vet_slot_status",
				columnNames = { "vet_id", "slot_start_utc", "status" }) })
public class Appointment extends BaseEntity {

	@NotNull
	@Column(name = "pet_id")
	private Integer petId;

	@NotNull
	@Column(name = "owner_id")
	private Integer ownerId;

	@ManyToOne(optional = true)
	@JoinColumn(name = "vet_id")
	private org.springframework.samples.petclinic.vet.Vet vet;

	@NotNull
	@Enumerated(EnumType.STRING)
	@Column(name = "type", length = 30, nullable = false)
	private AppointmentType type;

	@NotNull
	@Enumerated(EnumType.STRING)
	@Column(name = "status", length = 30, nullable = false)
	private AppointmentStatus status;

	@NotNull
	@Column(name = "slot_start_utc", nullable = false)
	private Instant slotStartUtc;

	@NotNull
	@Column(name = "slot_end_utc", nullable = false)
	private Instant slotEndUtc;

	@NotNull
	@Column(name = "requested_at_utc", nullable = false)
	private Instant requestedAtUtc;

	@NotBlank
	@Column(name = "reason", length = 1000, nullable = false)
	private String reason;

	@NotNull
	@Enumerated(EnumType.STRING)
	@Column(name = "channel", length = 20, nullable = false)
	private ConsultationChannel channel;

	@NotBlank
	@Column(name = "contact_value", length = 255, nullable = false)
	private String contactValue;

	@Column(name = "meeting_url", length = 500)
	private String meetingUrl;

	@Column(name = "session_id", length = 100)
	private String sessionId;

	@Column(name = "client_time_zone", length = 50)
	private String clientTimeZone;

	@Version
	@Column(name = "version")
	private Integer version;

	public Integer getPetId() {
		return this.petId;
	}

	public void setPetId(Integer petId) {
		this.petId = petId;
	}

	public Integer getOwnerId() {
		return this.ownerId;
	}

	public void setOwnerId(Integer ownerId) {
		this.ownerId = ownerId;
	}

	public org.springframework.samples.petclinic.vet.Vet getVet() {
		return this.vet;
	}

	public void setVet(org.springframework.samples.petclinic.vet.Vet vet) {
		this.vet = vet;
	}

	public AppointmentType getType() {
		return this.type;
	}

	public void setType(AppointmentType type) {
		this.type = type;
	}

	public AppointmentStatus getStatus() {
		return this.status;
	}

	public void setStatus(AppointmentStatus status) {
		this.status = status;
	}

	public Instant getSlotStartUtc() {
		return this.slotStartUtc;
	}

	public void setSlotStartUtc(Instant slotStartUtc) {
		this.slotStartUtc = slotStartUtc;
	}

	public Instant getSlotEndUtc() {
		return this.slotEndUtc;
	}

	public void setSlotEndUtc(Instant slotEndUtc) {
		this.slotEndUtc = slotEndUtc;
	}

	public Instant getRequestedAtUtc() {
		return this.requestedAtUtc;
	}

	public void setRequestedAtUtc(Instant requestedAtUtc) {
		this.requestedAtUtc = requestedAtUtc;
	}

	public String getReason() {
		return this.reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}

	public ConsultationChannel getChannel() {
		return this.channel;
	}

	public void setChannel(ConsultationChannel channel) {
		this.channel = channel;
	}

	public String getContactValue() {
		return this.contactValue;
	}

	public void setContactValue(String contactValue) {
		this.contactValue = contactValue;
	}

	public String getMeetingUrl() {
		return this.meetingUrl;
	}

	public void setMeetingUrl(String meetingUrl) {
		this.meetingUrl = meetingUrl;
	}

	public String getSessionId() {
		return this.sessionId;
	}

	public void setSessionId(String sessionId) {
		this.sessionId = sessionId;
	}

	public String getClientTimeZone() {
		return this.clientTimeZone;
	}

	public void setClientTimeZone(String clientTimeZone) {
		this.clientTimeZone = clientTimeZone;
	}

	public Integer getVersion() {
		return this.version;
	}

	public void setVersion(Integer version) {
		this.version = version;
	}

}
