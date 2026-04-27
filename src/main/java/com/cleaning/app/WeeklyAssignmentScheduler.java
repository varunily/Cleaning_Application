package com.cleaning.app;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class WeeklyAssignmentScheduler {
    private final CleaningService cleaningService;

    public WeeklyAssignmentScheduler(CleaningService cleaningService) {
        this.cleaningService = cleaningService;
    }

    @Scheduled(cron = "0 0 9 * * MON", zone = "America/New_York")
    public void sendMondayAssignments() {
        cleaningService.assignThisWeekAndNotify();
    }
}
