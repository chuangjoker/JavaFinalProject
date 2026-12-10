package com.example.ledger.recurring;

import com.example.ledger.expense.SplitForm;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** A split form plus the day of the month; {@code date} means "start date" here. */
public class RecurringForm extends SplitForm {

    @NotNull(message = "{validation.day.required}")
    @Min(value = 1, message = "{validation.day.range}")
    @Max(value = 31, message = "{validation.day.range}")
    private Integer dayOfMonth = 1;

    public Integer getDayOfMonth() {
        return dayOfMonth;
    }

    public void setDayOfMonth(Integer dayOfMonth) {
        this.dayOfMonth = dayOfMonth;
    }
}
