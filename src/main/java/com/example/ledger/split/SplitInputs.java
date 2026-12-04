package com.example.ledger.split;

import java.util.Collection;
import java.util.HashSet;

/** Input checks shared by every split rule. */
final class SplitInputs {

    private SplitInputs() {
    }

    static void requirePositiveTotal(long totalAmount) {
        if (totalAmount <= 0) {
            throw new IllegalArgumentException("Total amount must be positive: " + totalAmount);
        }
    }

    static void requireMembers(Collection<Long> memberIds) {
        if (memberIds.isEmpty()) {
            throw new IllegalArgumentException("At least one member is required");
        }
        if (new HashSet<>(memberIds).size() != memberIds.size()) {
            throw new IllegalArgumentException("A member can only be selected once");
        }
    }
}
