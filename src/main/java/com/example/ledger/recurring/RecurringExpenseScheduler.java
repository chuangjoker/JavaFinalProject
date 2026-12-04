package com.example.ledger.recurring;

import java.time.LocalDate;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Runs the generator once at startup (to catch up after downtime) and then every day. */
@Component
public class RecurringExpenseScheduler {

    private final RecurringExpenseService service;

    public RecurringExpenseScheduler(RecurringExpenseService service) {
        this.service = service;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void catchUpOnStartup() {
        service.generateDue(LocalDate.now());
    }

    @Scheduled(cron = "0 5 0 * * *")
    public void daily() {
        service.generateDue(LocalDate.now());
    }
}
