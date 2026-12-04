package com.example.ledger.recurring;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/** Works out which monthly due dates still need an expense generated. */
public final class RecurrenceSchedule {

    private RecurrenceSchedule() {
    }

    /**
     * @param startDate     nothing is generated before this day
     * @param dayOfMonth    1 to 31; in a shorter month the last day of that month is used
     * @param lastGenerated the latest due date already generated, or null if none
     * @param today         due dates after today are not generated yet
     * @return the due dates to generate now, oldest first (several if months were missed)
     */
    public static List<LocalDate> dueDates(LocalDate startDate, int dayOfMonth, LocalDate lastGenerated,
                                           LocalDate today) {
        List<LocalDate> due = new ArrayList<>();
        for (YearMonth month = YearMonth.from(startDate); !month.isAfter(YearMonth.from(today));
             month = month.plusMonths(1)) {
            LocalDate date = month.atDay(Math.min(dayOfMonth, month.lengthOfMonth()));
            boolean started = !date.isBefore(startDate);
            boolean arrived = !date.isAfter(today);
            boolean alreadyDone = lastGenerated != null && !date.isAfter(lastGenerated);
            if (started && arrived && !alreadyDone) {
                due.add(date);
            }
        }
        return due;
    }
}
