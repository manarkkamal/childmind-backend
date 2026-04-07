package com.childmind.backend.repository;

import com.childmind.backend.entity.SpecialistAvailability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SpecialistAvailabilityRepository extends JpaRepository<SpecialistAvailability, UUID> {

    List<SpecialistAvailability> findBySpecialistIdOrderByDayOfWeekAscStartTimeAsc(UUID specialistId);

    void deleteBySpecialistId(UUID specialistId);
}
