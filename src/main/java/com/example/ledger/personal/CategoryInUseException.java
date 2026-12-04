package com.example.ledger.personal;

public class CategoryInUseException extends RuntimeException {

    private final long entryCount;

    public CategoryInUseException(long entryCount) {
        super("Category is used by " + entryCount + " entries");
        this.entryCount = entryCount;
    }

    public long getEntryCount() {
        return entryCount;
    }
}
