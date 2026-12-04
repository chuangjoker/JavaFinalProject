package com.example.ledger.group;

public class InvalidInviteCodeException extends RuntimeException {

    public InvalidInviteCodeException() {
        super("No group has this invite code");
    }
}
