package com.example.ledger.balance;

import com.example.ledger.split.Share;
import java.util.List;

/** An expense one member paid for, with what each member owes for it. */
public record PaidExpense(long payerId, List<Share> shares) {
}
