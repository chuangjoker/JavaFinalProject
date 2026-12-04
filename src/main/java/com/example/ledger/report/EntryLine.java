package com.example.ledger.report;

import com.example.ledger.personal.EntryType;

/** One personal entry reduced to what the report needs. */
public record EntryLine(String categoryName, EntryType type, long amount) {
}
