package com.example.ledger.recurring;

import java.time.LocalDate;
import java.util.List;

public final class RecurringViews {

    private RecurringViews() {
    }

    public record RecurringView(long id, String description, long totalAmount, int dayOfMonth, String payerName,
                                String splitLabel, List<String> participantNames, LocalDate startDate,
                                boolean canEdit) {
    }
}
