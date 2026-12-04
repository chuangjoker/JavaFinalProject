package com.example.ledger.balance;

/** A Settlement: {@code fromId} paid {@code amount} to {@code toId}. */
public record Repayment(long fromId, long toId, long amount) {
}
