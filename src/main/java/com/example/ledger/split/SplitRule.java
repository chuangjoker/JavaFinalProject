package com.example.ledger.split;

import java.util.List;

/** Decides how the total of a shared expense is divided among the selected members. */
public interface SplitRule {

    /**
     * @param totalAmount total in whole TWD, must be positive
     * @return one share per member; the amounts always add up to {@code totalAmount}
     * @throws IllegalArgumentException if the rule cannot divide this total
     */
    List<Share> split(long totalAmount);
}
