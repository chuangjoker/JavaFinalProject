package com.example.ledger.expense;

import com.example.ledger.group.ExpenseGroup;
import com.example.ledger.user.User;
import java.math.BigDecimal;

/** Small helpers shared by the code that turns split forms into shares. */
public final class SplitSupport {

    private SplitSupport() {
    }

    /** @throws InvalidSplitException if the user is not a member of the group */
    public static User memberOf(ExpenseGroup group, Long userId) {
        return group.getMembers().stream()
                .filter(member -> member.getId().equals(userId))
                .findFirst()
                .orElseThrow(() -> new InvalidSplitException("error.split.members"));
    }

    /** 600.00 becomes 600 and 33.50 becomes 33.5, never the scientific form 6E+2. */
    public static BigDecimal tidy(BigDecimal value) {
        BigDecimal stripped = value.stripTrailingZeros();
        return stripped.scale() < 0 ? stripped.setScale(0) : stripped;
    }
}
