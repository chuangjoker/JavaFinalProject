package com.example.ledger.report;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.ledger.personal.EntryType;
import java.time.YearMonth;
import java.util.List;
import org.junit.jupiter.api.Test;

class ReportBuilderTest {

    private static final YearMonth DECEMBER = YearMonth.of(2026, 12);

    @Test
    void addsUpEntriesPerCategoryAndType() {
        List<EntryLine> entries = List.of(
                new EntryLine("餐飲", EntryType.EXPENSE, 120),
                new EntryLine("餐飲", EntryType.EXPENSE, 80),
                new EntryLine("薪水", EntryType.INCOME, 50000));

        MonthlyReport report = ReportBuilder.build(DECEMBER, entries, 0);

        assertThat(report.rows()).containsExactly(
                new CategoryTotal("薪水", 50000, 0),
                new CategoryTotal("餐飲", 0, 200));
    }

    @Test
    void aCategoryWithBothIncomeAndExpenseIsOneRow() {
        List<EntryLine> entries = List.of(
                new EntryLine("副業", EntryType.INCOME, 1000),
                new EntryLine("副業", EntryType.EXPENSE, 300));

        assertThat(ReportBuilder.build(DECEMBER, entries, 0).rows())
                .containsExactly(new CategoryTotal("副業", 1000, 300));
    }

    @Test
    void totalsAndNetCoverEveryRow() {
        List<EntryLine> entries = List.of(
                new EntryLine("餐飲", EntryType.EXPENSE, 200),
                new EntryLine("薪水", EntryType.INCOME, 50000));

        MonthlyReport report = ReportBuilder.build(DECEMBER, entries, 0);

        assertThat(report.totalIncome()).isEqualTo(50000);
        assertThat(report.totalExpense()).isEqualTo(200);
        assertThat(report.net()).isEqualTo(49800);
    }

    @Test
    void myShareOfSharedExpensesIsOneExtraExpenseRowCalledSplit() {
        List<EntryLine> entries = List.of(new EntryLine("餐飲", EntryType.EXPENSE, 200));

        MonthlyReport report = ReportBuilder.build(DECEMBER, entries, 340);

        assertThat(report.rows()).containsExactly(
                new CategoryTotal("餐飲", 0, 200),
                new CategoryTotal("分帳", 0, 340));
        assertThat(report.totalExpense()).isEqualTo(540);
    }

    @Test
    void anEmptyMonthHasNoRowsAndNoSplitRow() {
        MonthlyReport report = ReportBuilder.build(DECEMBER, List.of(), 0);

        assertThat(report.rows()).isEmpty();
        assertThat(report.totalIncome()).isZero();
        assertThat(report.totalExpense()).isZero();
        assertThat(report.month()).isEqualTo(DECEMBER);
    }
}
