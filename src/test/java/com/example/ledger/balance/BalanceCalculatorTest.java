package com.example.ledger.balance;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.ledger.split.Share;
import java.util.List;
import org.junit.jupiter.api.Test;

class BalanceCalculatorTest {

    private static final long ALICE = 1;
    private static final long BOB = 2;
    private static final long CAROL = 3;

    private static PaidExpense paidBy(long payer, Share... shares) {
        return new PaidExpense(payer, List.of(shares));
    }

    @Test
    void membersOweThePayerTheirShareButNotTheirOwn() {
        // Alice paid 300 and it was split equally between the three of them.
        PaidExpense dinner = paidBy(ALICE, new Share(ALICE, 100), new Share(BOB, 100), new Share(CAROL, 100));

        assertThat(BalanceCalculator.calculate(List.of(dinner), List.of())).containsExactly(
                new Debt(BOB, ALICE, 100),
                new Debt(CAROL, ALICE, 100));
    }

    @Test
    void debtsInOppositeDirectionsCancelOut() {
        PaidExpense alicePaid = paidBy(ALICE, new Share(BOB, 100));
        PaidExpense bobPaid = paidBy(BOB, new Share(ALICE, 40));

        assertThat(BalanceCalculator.calculate(List.of(alicePaid, bobPaid), List.of()))
                .containsExactly(new Debt(BOB, ALICE, 60));
    }

    @Test
    void debtsFromSeveralExpensesAddUp() {
        PaidExpense lunch = paidBy(ALICE, new Share(BOB, 50));
        PaidExpense taxi = paidBy(ALICE, new Share(BOB, 70));

        assertThat(BalanceCalculator.calculate(List.of(lunch, taxi), List.of()))
                .containsExactly(new Debt(BOB, ALICE, 120));
    }

    @Test
    void aSettlementReducesTheDebt() {
        PaidExpense dinner = paidBy(ALICE, new Share(BOB, 100));

        assertThat(BalanceCalculator.calculate(List.of(dinner), List.of(new Repayment(BOB, ALICE, 30))))
                .containsExactly(new Debt(BOB, ALICE, 70));
    }

    @Test
    void aFullySettledPairDisappears() {
        PaidExpense dinner = paidBy(ALICE, new Share(BOB, 100));

        assertThat(BalanceCalculator.calculate(List.of(dinner), List.of(new Repayment(BOB, ALICE, 100))))
                .isEmpty();
    }

    @Test
    void payingMoreThanOwedTurnsTheDebtAround() {
        PaidExpense dinner = paidBy(ALICE, new Share(BOB, 100));

        assertThat(BalanceCalculator.calculate(List.of(dinner), List.of(new Repayment(BOB, ALICE, 150))))
                .containsExactly(new Debt(ALICE, BOB, 50));
    }

    @Test
    void nothingIsOwedWithoutExpenses() {
        assertThat(BalanceCalculator.calculate(List.of(), List.of())).isEmpty();
    }
}
