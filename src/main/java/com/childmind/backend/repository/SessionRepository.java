package com.childmind.backend.repository;

import com.childmind.backend.entity.Session;
import com.childmind.backend.enums.SessionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Repository
public interface SessionRepository extends JpaRepository<Session, UUID> {
    List<Session> findByParentId(UUID parentId);
    List<Session> findBySpecialistId(UUID specialistId);
    List<Session> findByStatus(SessionStatus status);

    List<Session> findBySpecialistIdAndStatusIn(UUID specialistId, Collection<SessionStatus> statuses);

    void deleteByStatusAndExpiresAtBefore(SessionStatus status, LocalDateTime before);
}