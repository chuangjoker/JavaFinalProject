package com.example.ledger.split;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Splits by percentage. Each share is rounded down, then the units left over go one by one to the members
 * with the largest fractional parts (largest remainder method); ties favour the earlier member.
 */
public class PercentageSplit implements SplitRule {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final List<Long> memberIds;
    private final List<BigDecimal> percents;

    public PercentageSplit(Map<Long, BigDecimal> percentByMember) {
        SplitInputs.requireMembers(percentByMember.keySet());
        BigDecimal sum = BigDecimal.ZERO;
        for (Map.Entry<Long, BigDecimal> entry : percentByMember.entrySet()) {
            BigDecimal percent = entry.getValue();
            if (percent.signum() < 0) {
                throw new IllegalArgumentException("Percentage cannot be negative for member " + entry.getKey());
            }
            if (percent.stripTrailingZeros().scale() > 2) {
                throw new IllegalArgumentException("At most two decimal places are allowed: " + percent);
            }
            sum = sum.add(percent);
        }
        if (sum.compareTo(HUNDRED) != 0) {
            throw new IllegalArgumentException("Percentages must add up to 100 but add up to " + sum);
        }
        this.memberIds = List.copyOf(percentByMember.keySet());
        this.percents = List.copyOf(percentByMember.values());
    }

    @Override
    public List<Share> split(long totalAmount) {
        SplitInputs.requirePositiveTotal(totalAmount);
        int count = memberIds.size();
        long[] amounts = new long[count];
        BigDecimal[] fractions = new BigDecimal[count];
        long assigned = 0;

        for (int i = 0; i < count; i++) {
            BigDecimal exact = percents.get(i).multiply(BigDecimal.valueOf(totalAmount)).divide(HUNDRED);
            BigDecimal rounded = exact.setScale(0, RoundingMode.DOWN);
            amounts[i] = rounded.longValueExact();
            fractions[i] = exact.subtract(rounded);
            assigned += amounts[i];
        }

        List<Integer> byLargestFraction = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            byLargestFraction.add(i);
        }
        // Stable sort keeps the earlier member first when fractions are equal.
        byLargestFraction.sort(Comparator.comparing((Integer i) -> fractions[i]).reversed());

        long leftover = totalAmount - assigned;
        for (int k = 0; k < leftover; k++) {
            amounts[byLargestFraction.get(k)]++;
        }

        List<Share> shares = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            shares.add(new Share(memberIds.get(i), amounts[i]));
        }
        return shares;
    }
}
