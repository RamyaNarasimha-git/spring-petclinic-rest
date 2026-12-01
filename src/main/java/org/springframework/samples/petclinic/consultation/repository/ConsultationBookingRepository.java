package org.springframework.samples.petclinic.consultation.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.samples.petclinic.consultation.ConsultationBooking;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface ConsultationBookingRepository extends JpaRepository<ConsultationBooking, Integer> {

    @Query("SELECT cb FROM ConsultationBooking cb WHERE cb.id = :id AND cb.pet.owner.id = :ownerId")
    Optional<ConsultationBooking> findByIdAndOwnerId(@Param("id") Integer id, @Param("ownerId") Integer ownerId);

    @Query("SELECT cb FROM ConsultationBooking cb WHERE cb.pet.id = :petId ORDER BY cb.startAtUtc DESC")
    List<ConsultationBooking> findByPetIdOrderByStartAtUtcDesc(@Param("petId") Integer petId);

    @Query("SELECT cb FROM ConsultationBooking cb WHERE cb.vet.id = :vetId " +
           "AND cb.startAtUtc < :endTime AND cb.endAtUtc > :startTime")
    List<ConsultationBooking> findOverlappingBookings(
        @Param("vetId") Integer vetId,
        @Param("startTime") Instant startTime,
        @Param("endTime") Instant endTime
    );
}
