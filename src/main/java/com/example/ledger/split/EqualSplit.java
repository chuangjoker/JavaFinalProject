package com.example.ledger.split;

import java.util.ArrayList;
import java.util.List;

public class EqualSplit implements SplitRule {

    private final List<Long> memberIds;

    public EqualSplit(List<Long> memberIds) {
        SplitInputs.requireMembers(memberIds);
        this.memberIds = List.copyOf(memberIds);
    }

    @Override
    public List<Share> split(long totalAmount) {
        SplitInputs.requirePositiveTotal(totalAmount);
        int count = memberIds.size();
        long each = totalAmount / count;
        long leftover = totalAmount % count;

        List<Share> shares = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            // The first `leftover` members each pay one extra unit, so the shares always add up to the total.
            shares.add(new Share(memberIds.get(i), each + (i < leftover ? 1 : 0)));
        }
        return shares;
    }
}
