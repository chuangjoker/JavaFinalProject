package com.example.ledger.split;

import java.util.List;
import java.util.Map;

public class ExactSplit implements SplitRule {

    private final List<Share> shares;

    public ExactSplit(Map<Long, Long> amountByMember) {
        SplitInputs.requireMembers(amountByMember.keySet());
        amountByMember.forEach((memberId, amount) -> {
            if (amount < 0) {
                throw new IllegalArgumentException("Amount cannot be negative for member " + memberId);
            }
        });
        this.shares = amountByMember.entrySet().stream()
                .map(entry -> new Share(entry.getKey(), entry.getValue()))
                .toList();
    }

    @Override
    public List<Share> split(long totalAmount) {
        SplitInputs.requirePositiveTotal(totalAmount);
        long sum = shares.stream().mapToLong(Share::amount).sum();
        if (sum != totalAmount) {
            throw new IllegalArgumentException("Amounts add up to " + sum + " but the total is " + totalAmount);
        }
        return shares;
    }
}
