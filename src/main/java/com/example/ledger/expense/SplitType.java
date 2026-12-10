package com.example.ledger.expense;

/** The name shown to people comes from the message bundle under {@link #getMessageKey()}. */
public enum SplitType {
    EQUAL, EXACT, PERCENTAGE;

    public String getMessageKey() {
        return "splitType." + name();
    }
}
