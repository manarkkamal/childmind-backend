package com.childmind.backend.repository;

import com.childmind.backend.entity.Specialist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SpecialistRepository extends JpaRepository<Specialist, UUID> {
    Optional<Specialist> findByUserId(UUID userId);
    boolean existsByUserId(UUID userId);
}