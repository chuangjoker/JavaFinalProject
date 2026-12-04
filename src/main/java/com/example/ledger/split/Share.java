package com.example.ledger.split;

/** The amount, in whole TWD, one member owes for a shared expense. */
public record Share(long memberId, long amount) {
}
