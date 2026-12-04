package com.example.ledger.split;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ExactSplitTest {

    private static Map<Long, Long> amounts(long first, long second, long third) {
        Map<Long, Long> map = new LinkedHashMap<>();
        map.put(1L, first);
        map.put(2L, second);
        map.put(3L, third);
        return map;
    }

    @Test
    void returnsTheGivenAmountsWhenTheyAddUpToTheTotal() {
        SplitRule rule = new ExactSplit(amounts(500, 300, 200));

        assertThat(rule.split(1000)).containsExactly(
                new Share(1, 500),
                new Share(2, 300),
                new Share(3, 200));
    }

    @Test
    void rejectsAmountsThatDoNotAddUpToTheTotal() {
        SplitRule rule = new ExactSplit(amounts(500, 300, 100));

        assertThatThrownBy(() -> rule.split(1000)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsANegativeAmount() {
        assertThatThrownBy(() -> new ExactSplit(amounts(1100, -100, 0)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsAnEmptySelection() {
        assertThatThrownBy(() -> new ExactSplit(Map.of())).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsATotalThatIsNotPositive() {
        SplitRule rule = new ExactSplit(amounts(0, 0, 0));

        assertThatThrownBy(() -> rule.split(0)).isInstanceOf(IllegalArgumentException.class);
    }
}
