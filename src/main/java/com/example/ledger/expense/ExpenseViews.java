package com.example.ledger.expense;

import java.time.LocalDate;
import java.util.List;

public final class ExpenseViews {

    private ExpenseViews() {
    }

    public record ShareView(String memberName, long amount) {
    }

    public record ExpenseView(long id, String description, LocalDate date, long totalAmount, String payerName,
                              String splitLabel, List<ShareView> shares, boolean canEdit) {
    }
}
