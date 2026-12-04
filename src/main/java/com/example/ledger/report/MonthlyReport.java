package com.example.ledger.report;

import java.time.YearMonth;
import java.util.List;

public record MonthlyReport(YearMonth month, List<CategoryTotal> rows, long totalIncome, long totalExpense) {

    public long net() {
        return totalIncome - totalExpense;
    }
}
