package com.childmind.backend.service;

import com.childmind.backend.entity.Session;
import com.childmind.backend.enums.SessionStatus;
import com.childmind.backend.repository.SessionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class SessionExpiryService {

    private final SessionRepository sessionRepository;

    public SessionExpiryService(SessionRepository sessionRepository) {
        this.sessionRepository = sessionRepository;
    }

    /**
     * Removes unpaid provisional bookings so the slot is free again.
     */
    @Transactional
    public void deleteUnpaidSessionsPastDeadline() {
        sessionRepository.deleteByStatusAndExpiresAtBefore(
                SessionStatus.AWAITING_PAYMENT,
                LocalDateTime.now());
    }

    /**
     * If still AWAITING_PAYMENT but past {@link Session#getExpiresAt()}, deletes the row.
     *
     * @return true if the session was deleted
     */
    @Transactional
    public boolean deleteIfOverdue(Session session) {
        if (session.getStatus() != SessionStatus.AWAITING_PAYMENT) {
            return false;
        }
        if (!LocalDateTime.now().isAfter(session.getExpiresAt())) {
            return false;
        }
        sessionRepository.delete(session);
        return true;
    }
}
