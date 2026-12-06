package com.example.ledger.balance;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Rearranges who owes whom so everyone ends up with the same net position using as few
 * payments as practical. Greedy: the biggest debtor pays the biggest creditor until one is settled.
 */
public final class DebtSimplifier {

    private DebtSimplifier() {
    }

    public static List<Debt> simplify(List<Debt> debts) {
        Map<Long, Long> net = new TreeMap<>();
        for (Debt debt : debts) {
            net.merge(debt.debtorId(), -debt.amount(), Long::sum);
            net.merge(debt.creditorId(), debt.amount(), Long::sum);
        }
        List<Position> debtors = positions(net, false);
        List<Position> creditors = positions(net, true);

        List<Debt> result = new ArrayList<>();
        while (!debtors.isEmpty() && !creditors.isEmpty()) {
            debtors.sort(BIGGEST_FIRST);
            creditors.sort(BIGGEST_FIRST);
            Position debtor = debtors.get(0);
            Position creditor = creditors.get(0);
            long amount = Math.min(debtor.amount, creditor.amount);
            result.add(new Debt(debtor.memberId, creditor.memberId, amount));
            debtor.amount -= amount;
            creditor.amount -= amount;
            if (debtor.amount == 0) {
                debtors.remove(debtor);
            }
            if (creditor.amount == 0) {
                creditors.remove(creditor);
            }
        }
        result.sort(Comparator.comparingLong(Debt::debtorId).thenComparingLong(Debt::creditorId));
        return result;
    }

    private static final class Position {
        final long memberId;
        long amount;

        Position(long memberId, long amount) {
            this.memberId = memberId;
            this.amount = amount;
        }
    }

    private static final Comparator<Position> BIGGEST_FIRST =
            Comparator.<Position>comparingLong(p -> -p.amount).thenComparingLong(p -> p.memberId);

    private static List<Position> positions(Map<Long, Long> net, boolean creditors) {
        List<Position> list = new ArrayList<>();
        net.forEach((memberId, balance) -> {
            if (creditors && balance > 0) {
                list.add(new Position(memberId, balance));
            } else if (!creditors && balance < 0) {
                list.add(new Position(memberId, -balance));
            }
        });
        return list;
    }
}
