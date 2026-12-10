package com.example.ledger.report;

public record CategoryTotal(String categoryName, long income, long expense) {

    /** True for the row that holds the user's share of group expenses; the page gives it a translated name. */
    public boolean isShared() {
        return ReportBuilder.SPLIT_ROW.equals(categoryName);
    }
}
