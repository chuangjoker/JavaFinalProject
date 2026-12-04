package com.example.ledger.expense;

import com.example.ledger.split.EqualSplit;
import com.example.ledger.split.ExactSplit;
import com.example.ledger.split.PercentageSplit;
import com.example.ledger.split.SplitRule;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Turns what a form submitted into the matching {@link SplitRule}. */
final class SplitRuleFactory {

    private SplitRuleFactory() {
    }

    /**
     * @throws IllegalArgumentException if the input is missing or not a whole number where one is required
     */
    static SplitRule create(SplitType type, List<Long> participantIds, Map<Long, BigDecimal> values) {
        // A fixed order makes the "who gets the leftover unit" rule predictable.
        List<Long> ordered = participantIds.stream().sorted().toList();
        return switch (type) {
            case EQUAL -> new EqualSplit(ordered);
            case EXACT -> new ExactSplit(exactAmounts(ordered, values));
            case PERCENTAGE -> new PercentageSplit(percentages(ordered, values));
        };
    }

    private static Map<Long, Long> exactAmounts(List<Long> ordered, Map<Long, BigDecimal> values) {
        Map<Long, Long> amounts = new LinkedHashMap<>();
        for (Long id : ordered) {
            BigDecimal value = required(values, id);
            try {
                amounts.put(id, value.longValueExact());
            } catch (ArithmeticException e) {
                throw new IllegalArgumentException("Amount must be a whole number: " + value);
            }
        }
        return amounts;
    }

    private static Map<Long, BigDecimal> percentages(List<Long> ordered, Map<Long, BigDecimal> values) {
        Map<Long, BigDecimal> percents = new LinkedHashMap<>();
        for (Long id : ordered) {
            percents.put(id, required(values, id));
        }
        return percents;
    }

    private static BigDecimal required(Map<Long, BigDecimal> values, Long id) {
        BigDecimal value = values.get(id);
        if (value == null) {
            throw new IllegalArgumentException("Missing value for member " + id);
        }
        return value;
    }
}
