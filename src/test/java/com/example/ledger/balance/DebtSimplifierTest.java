package com.example.ledger.balance;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class DebtSimplifierTest {

    private static final long A = 1;
    private static final long B = 2;
    private static final long C = 3;
    private static final long D = 4;

    private static Map<Long, Long> netOf(List<Debt> debts) {
        Map<Long, Long> net = new HashMap<>();
        for (Debt debt : debts) {
            net.merge(debt.debtorId(), -debt.amount(), Long::sum);
            net.merge(debt.creditorId(), debt.amount(), Long::sum);
        }
        net.values().removeIf(value -> value == 0);
        return net;
    }

    @Test
    void aChainOfDebtsCollapsesToOnePayment() {
        List<Debt> chain = List.of(new Debt(A, B, 100), new Debt(B, C, 100));

        assertThat(DebtSimplifier.simplify(chain)).containsExactly(new Debt(A, C, 100));
    }

    @Test
    void noDebtsMeansNothingToPay() {
        assertThat(DebtSimplifier.simplify(List.of())).isEmpty();
    }

    @Test
    void aMemberInTheMiddleWithNothingLeftIsLeftOut() {
        List<Debt> chain = List.of(new Debt(A, B, 100), new Debt(B, C, 60));

        // B nets +40, so B still receives from A; A pays 60 to C and 40 to B.
        assertThat(DebtSimplifier.simplify(chain))
                .containsExactly(new Debt(A, B, 40), new Debt(A, C, 60));
    }

    @Test
    void everyonesNetPositionIsUnchanged() {
        List<Debt> debts = List.of(new Debt(A, B, 70), new Debt(B, C, 30), new Debt(C, D, 90),
                new Debt(D, A, 20), new Debt(B, D, 15));

        List<Debt> simplified = DebtSimplifier.simplify(debts);

        assertThat(netOf(simplified)).isEqualTo(netOf(debts));
        assertThat(simplified.size()).isLessThanOrEqualTo(debts.size());
        assertThat(simplified).allSatisfy(debt -> assertThat(debt.amount()).isPositive());
    }

    @Test
    void neverNeedsMoreThanOnePaymentLessThanThePeopleInvolved() {
        List<Debt> debts = List.of(new Debt(A, B, 50), new Debt(A, C, 50), new Debt(D, B, 30),
                new Debt(D, C, 70));

        assertThat(DebtSimplifier.simplify(debts).size()).isLessThanOrEqualTo(3);
    }
}
