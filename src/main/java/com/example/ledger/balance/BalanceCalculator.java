package com.example.ledger.balance;

import com.example.ledger.split.Share;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/** Works out who owes whom, from the expenses paid and the repayments made. Nothing is stored. */
public final class BalanceCalculator {

    private BalanceCalculator() {
    }

    private record Pair(long debtorId, long creditorId) {
        Pair reversed() {
            return new Pair(creditorId, debtorId);
        }
    }

    public static List<Debt> calculate(List<PaidExpense> expenses, List<Repayment> repayments) {
        Map<Pair, Long> owed = new HashMap<>();
        for (PaidExpense expense : expenses) {
            for (Share share : expense.shares()) {
                if (share.memberId() != expense.payerId()) {
                    owed.merge(new Pair(share.memberId(), expense.payerId()), share.amount(), Long::sum);
                }
            }
        }
        for (Repayment repayment : repayments) {
            owed.merge(new Pair(repayment.fromId(), repayment.toId()), -repayment.amount(), Long::sum);
        }
        return netPerPair(owed);
    }

    /** Collapses "A owes B" and "B owes A" into one debt in the direction that is left over. */
    private static List<Debt> netPerPair(Map<Pair, Long> owed) {
        Set<Pair> seen = new TreeSet<>(Comparator.comparingLong(Pair::debtorId).thenComparingLong(Pair::creditorId));
        List<Debt> debts = new ArrayList<>();
        for (Pair pair : owed.keySet()) {
            if (seen.contains(pair.reversed())) {
                continue;
            }
            seen.add(pair);
            long net = owed.getOrDefault(pair, 0L) - owed.getOrDefault(pair.reversed(), 0L);
            if (net > 0) {
                debts.add(new Debt(pair.debtorId(), pair.creditorId(), net));
            } else if (net < 0) {
                debts.add(new Debt(pair.creditorId(), pair.debtorId(), -net));
            }
        }
        debts.sort(Comparator.comparingLong(Debt::debtorId).thenComparingLong(Debt::creditorId));
        return debts;
    }
}
