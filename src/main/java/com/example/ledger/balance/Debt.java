package com.example.ledger.balance;

/** A Balance between two members: {@code debtorId} owes {@code creditorId} the amount (always positive). */
public record Debt(long debtorId, long creditorId, long amount) {
}
