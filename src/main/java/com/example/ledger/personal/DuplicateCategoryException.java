package com.example.ledger.personal;

public class DuplicateCategoryException extends RuntimeException {

    public DuplicateCategoryException(String name) {
        super("Category already exists: " + name);
    }
}
