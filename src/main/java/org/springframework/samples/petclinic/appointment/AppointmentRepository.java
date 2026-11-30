package org.springframework.samples.petclinic.appointment;

import java.time.Instant;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AppointmentRepository extends JpaRepository<Appointment, Integer> {

	List<Appointment> findByOwnerIdAndPetIdOrderBySlotStartUtcDesc(Integer ownerId, Integer petId);

	@Query("select count(a) from Appointment a where a.petId = :petId and a.status = 'SCHEDULED'")
	long countActiveByPetId(@Param("petId") Integer petId);

	@Query("select count(a) from Appointment a where a.vet.id = :vetId and a.slotStartUtc = :start and a.status = 'SCHEDULED'")
	long countConflicts(@Param("vetId") Integer vetId, @Param("start") Instant start);

}
