package org.springframework.samples.petclinic.consultation.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.samples.petclinic.consultation.VetTimeSlot;
import org.springframework.stereotype.Repository;

@Repository
public interface VetTimeSlotRepository extends JpaRepository<VetTimeSlot, Integer> {
}
