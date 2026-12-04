package com.example.ledger.recurring;

import com.example.ledger.expense.SplitForm;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** A split form plus the day of the month; {@code date} means "start date" here. */
public class RecurringForm extends SplitForm {

    @NotNull(message = "請輸入每月幾號")
    @Min(value = 1, message = "日期必須在 1 到 31 之間")
    @Max(value = 31, message = "日期必須在 1 到 31 之間")
    private Integer dayOfMonth = 1;

    public Integer getDayOfMonth() {
        return dayOfMonth;
    }

    public void setDayOfMonth(Integer dayOfMonth) {
        this.dayOfMonth = dayOfMonth;
    }
}
