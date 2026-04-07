package com.childmind.backend.repository;

import com.childmind.backend.entity.UserLanguage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface UserLanguageRepository extends JpaRepository<UserLanguage, UUID> {
    List<UserLanguage> findByUserId(UUID userId);
}