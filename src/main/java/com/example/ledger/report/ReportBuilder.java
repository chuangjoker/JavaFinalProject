package com.example.ledger.report;

import com.example.ledger.personal.EntryType;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class ReportBuilder {

    /** Label of the row that holds the user's share of group expenses. */
    public static final String SPLIT_ROW = "分帳";

    private ReportBuilder() {
    }

    /**
     * @param sharedExpenseTotal what the user owes for shared expenses this month (their own shares only)
     */
    public static MonthlyReport build(YearMonth month, List<EntryLine> entries, long sharedExpenseTotal) {
        Map<String, long[]> perCategory = new TreeMap<>();
        for (EntryLine entry : entries) {
            long[] totals = perCategory.computeIfAbsent(entry.categoryName(), name -> new long[2]);
            totals[entry.type() == EntryType.INCOME ? 0 : 1] += entry.amount();
        }

        List<CategoryTotal> rows = new ArrayList<>();
        perCategory.forEach((name, totals) -> rows.add(new CategoryTotal(name, totals[0], totals[1])));
        if (sharedExpenseTotal > 0) {
            rows.add(new CategoryTotal(SPLIT_ROW, 0, sharedExpenseTotal));
        }

        long income = rows.stream().mapToLong(CategoryTotal::income).sum();
        long expense = rows.stream().mapToLong(CategoryTotal::expense).sum();
        return new MonthlyReport(month, rows, income, expense);
    }
}
