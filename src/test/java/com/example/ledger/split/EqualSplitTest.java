package com.example.ledger.split;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;

class EqualSplitTest {

    @Test
    void splitsEvenlyWhenTheTotalDividesExactly() {
        SplitRule rule = new EqualSplit(List.of(1L, 2L, 3L));

        assertThat(rule.split(900)).containsExactly(
                new Share(1, 300),
                new Share(2, 300),
                new Share(3, 300));
    }

    @Test
    void givesTheLeftoverToTheFirstMembersOneUnitEach() {
        assertThat(new EqualSplit(List.of(1L, 2L, 3L)).split(100)).containsExactly(
                new Share(1, 34),
                new Share(2, 33),
                new Share(3, 33));

        assertThat(new EqualSplit(List.of(1L, 2L, 3L, 4L)).split(10)).containsExactly(
                new Share(1, 3),
                new Share(2, 3),
                new Share(3, 2),
                new Share(4, 2));
    }

    @Test
    void rejectsATotalThatIsNotPositive() {
        SplitRule rule = new EqualSplit(List.of(1L, 2L));

        assertThatThrownBy(() -> rule.split(0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> rule.split(-100)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsAnEmptyMemberList() {
        assertThatThrownBy(() -> new EqualSplit(List.of())).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsTheSameMemberTwice() {
        assertThatThrownBy(() -> new EqualSplit(List.of(1L, 2L, 1L))).isInstanceOf(IllegalArgumentException.class);
    }
}
