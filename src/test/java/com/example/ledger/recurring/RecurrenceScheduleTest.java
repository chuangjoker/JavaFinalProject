package com.example.ledger.recurring;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class RecurrenceScheduleTest {

    private static LocalDate d(int year, int month, int day) {
        return LocalDate.of(year, month, day);
    }

    @Test
    void catchesUpEveryMissedMonthUpToToday() {
        assertThat(RecurrenceSchedule.dueDates(d(2026, 10, 1), 5, null, d(2026, 12, 10)))
                .containsExactly(d(2026, 10, 5), d(2026, 11, 5), d(2026, 12, 5));
    }

    @Test
    void aDueDayThatHasNotArrivedYetIsNotGenerated() {
        assertThat(RecurrenceSchedule.dueDates(d(2026, 10, 1), 5, null, d(2026, 12, 3)))
                .containsExactly(d(2026, 10, 5), d(2026, 11, 5));
    }

    @Test
    void aDueDayThatIsTodayIsGenerated() {
        assertThat(RecurrenceSchedule.dueDates(d(2026, 12, 1), 5, null, d(2026, 12, 5)))
                .containsExactly(d(2026, 12, 5));
    }

    @Test
    void nothingIsGeneratedBeforeTheStartDate() {
        // Started on the 20th, so the 5th of that month has already passed.
        assertThat(RecurrenceSchedule.dueDates(d(2026, 10, 20), 5, null, d(2026, 12, 10)))
                .containsExactly(d(2026, 11, 5), d(2026, 12, 5));
        assertThat(RecurrenceSchedule.dueDates(d(2027, 1, 1), 5, null, d(2026, 12, 10))).isEmpty();
    }

    @Test
    void onlyDatesAfterTheLastGeneratedOneAreReturned() {
        assertThat(RecurrenceSchedule.dueDates(d(2026, 10, 1), 5, d(2026, 11, 5), d(2026, 12, 10)))
                .containsExactly(d(2026, 12, 5));
    }

    @Test
    void runningAgainWhenEverythingIsGeneratedReturnsNothing() {
        assertThat(RecurrenceSchedule.dueDates(d(2026, 10, 1), 5, d(2026, 12, 5), d(2026, 12, 10))).isEmpty();
    }

    @Test
    void aDayThatDoesNotExistInAMonthFallsOnItsLastDay() {
        assertThat(RecurrenceSchedule.dueDates(d(2026, 1, 1), 31, null, d(2026, 4, 30)))
                .containsExactly(d(2026, 1, 31), d(2026, 2, 28), d(2026, 3, 31), d(2026, 4, 30));
    }

    @Test
    void leapYearFebruaryHas29Days() {
        assertThat(RecurrenceSchedule.dueDates(d(2028, 2, 1), 30, null, d(2028, 2, 29)))
                .containsExactly(d(2028, 2, 29));
    }

    @Test
    void crossesYearBoundaries() {
        assertThat(RecurrenceSchedule.dueDates(d(2026, 11, 1), 15, null, d(2027, 1, 20)))
                .containsExactly(d(2026, 11, 15), d(2026, 12, 15), d(2027, 1, 15));
    }
}
