package com.example.ledger.split;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class PercentageSplitTest {

    private static Map<Long, BigDecimal> percents(String... values) {
        Map<Long, BigDecimal> map = new LinkedHashMap<>();
        for (int i = 0; i < values.length; i++) {
            map.put((long) (i + 1), new BigDecimal(values[i]));
        }
        return map;
    }

    @Test
    void dividesTheTotalByTheGivenPercentages() {
        SplitRule rule = new PercentageSplit(percents("50", "30", "20"));

        assertThat(rule.split(1000)).containsExactly(
                new Share(1, 500),
                new Share(2, 300),
                new Share(3, 200));
    }

    @Test
    void rejectsPercentagesThatDoNotAddUpTo100() {
        assertThatThrownBy(() -> new PercentageSplit(percents("50", "30", "10")))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new PercentageSplit(percents("60", "30", "20")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void givesTheLeftoverToTheLargestFractionalPart() {
        // 33.33% of 100 is 33.33, 33.34% is 33.34: the spare unit belongs to the 33.34% member.
        SplitRule rule = new PercentageSplit(percents("33.33", "33.33", "33.34"));

        assertThat(rule.split(100)).containsExactly(
                new Share(1, 33),
                new Share(2, 33),
                new Share(3, 34));
    }

    @Test
    void breaksTiesInFavourOfTheEarlierMember() {
        SplitRule rule = new PercentageSplit(percents("25", "25", "25", "25"));

        assertThat(rule.split(10)).containsExactly(
                new Share(1, 3),
                new Share(2, 3),
                new Share(3, 2),
                new Share(4, 2));
    }

    @Test
    void sharesAlwaysAddUpToTheTotal() {
        SplitRule rule = new PercentageSplit(percents("33.33", "33.33", "33.34"));

        for (long total : new long[] {1, 2, 3, 7, 100, 999, 12345}) {
            long sum = rule.split(total).stream().mapToLong(Share::amount).sum();
            assertThat(sum).as("total %d", total).isEqualTo(total);
        }
    }

    @Test
    void rejectsANegativePercentage() {
        assertThatThrownBy(() -> new PercentageSplit(percents("110", "-10")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsMoreThanTwoDecimalPlaces() {
        assertThatThrownBy(() -> new PercentageSplit(percents("33.333", "66.667")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsAnEmptySelectionAndANonPositiveTotal() {
        assertThatThrownBy(() -> new PercentageSplit(Map.of())).isInstanceOf(IllegalArgumentException.class);
        SplitRule rule = new PercentageSplit(percents("100"));
        assertThatThrownBy(() -> rule.split(0)).isInstanceOf(IllegalArgumentException.class);
    }
}
