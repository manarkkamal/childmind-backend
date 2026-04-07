package com.childmind.backend.scheduler;

import com.childmind.backend.service.SessionExpiryService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class SessionExpiryScheduler {

    private final SessionExpiryService sessionExpiryService;

    public SessionExpiryScheduler(SessionExpiryService sessionExpiryService) {
        this.sessionExpiryService = sessionExpiryService;
    }

    @Scheduled(fixedDelayString = "${session.expiry.check-interval-ms:60000}")
    public void deleteUnpaidSessionsPastDeadline() {
        sessionExpiryService.deleteUnpaidSessionsPastDeadline();
    }
}
