package com.example.ledger.balance;

import java.time.LocalDate;

public final class BalanceViews {

    private BalanceViews() {
    }

    public record BalanceView(String debtorName, String creditorName, long amount) {
    }

    public record SettlementView(String fromName, String toName, long amount, LocalDate date) {
    }
}
