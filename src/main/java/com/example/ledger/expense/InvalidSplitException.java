package com.example.ledger.expense;

/** The submitted split cannot be saved; the message is shown to the user. */
public class InvalidSplitException extends RuntimeException {

    public InvalidSplitException(String message) {
        super(message);
    }
}
