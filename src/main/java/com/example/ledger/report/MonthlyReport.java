package com.example.ledger.report;

import java.time.YearMonth;
import java.util.List;

public record MonthlyReport(YearMonth month, List<CategoryTotal> rows, long totalIncome, long totalExpense) {

    /** The categories that have spending, which are the slices of the pie chart. */
    public List<CategoryTotal> expenseRows() {
        return rows.stream().filter(row -> row.expense() > 0).toList();
    }

    public long net() {
        return totalIncome - totalExpense;
    }
}
