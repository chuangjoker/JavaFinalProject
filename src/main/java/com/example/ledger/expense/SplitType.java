package com.example.ledger.expense;

public enum SplitType {
    EQUAL("平均分攤"),
    EXACT("指定金額"),
    PERCENTAGE("百分比");

    private final String label;

    SplitType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
