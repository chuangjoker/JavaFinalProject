package com.example.ledger.personal;

/** The name shown to people comes from the message bundle under {@link #getMessageKey()}. */
public enum EntryType {
    INCOME, EXPENSE;

    public String getMessageKey() {
        return "entryType." + name();
    }
}
