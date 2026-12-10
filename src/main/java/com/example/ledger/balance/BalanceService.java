package com.example.ledger.balance;

import com.example.ledger.balance.BalanceViews.BalanceView;
import com.example.ledger.balance.BalanceViews.SettlementView;
import com.example.ledger.expense.SharedExpenseRepository;
import com.example.ledger.group.ExpenseGroup;
import com.example.ledger.group.GroupService;
import com.example.ledger.split.Share;
import com.example.ledger.user.User;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class BalanceService {

    private final SharedExpenseRepository expenses;
    private final SettlementRepository settlements;
    private final GroupService groupService;

    public BalanceService(SharedExpenseRepository expenses, SettlementRepository settlements,
                          GroupService groupService) {
        this.expenses = expenses;
        this.settlements = settlements;
        this.groupService = groupService;
    }

    @Transactional(readOnly = true)
    public List<BalanceView> balancesFor(User me, Long groupId) {
        ExpenseGroup group = groupService.requireMember(me, groupId);
        List<PaidExpense> paid = expenses.findByGroupOrderByDateDescIdDesc(group).stream()
                .map(expense -> new PaidExpense(expense.getPayer().getId(), expense.getShares().stream()
                        .map(share -> new Share(share.getMember().getId(), share.getAmount()))
                        .toList()))
                .toList();
        List<Repayment> repayments = settlements.findByGroupOrderByDateDescIdDesc(group).stream()
                .map(s -> new Repayment(s.getFromMember().getId(), s.getToMember().getId(), s.getAmount()))
                .toList();

        Map<Long, String> names = group.getMembers().stream()
                .collect(Collectors.toMap(User::getId, User::getDisplayName, (a, b) -> a));
        List<Debt> debts = BalanceCalculator.calculate(paid, repayments);
        if (group.isSimplifyDebts()) {
            debts = DebtSimplifier.simplify(debts);
        }
        return debts.stream()
                .map(debt -> new BalanceView(names.get(debt.debtorId()), names.get(debt.creditorId()), debt.amount()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SettlementView> settlementsFor(User me, Long groupId) {
        ExpenseGroup group = groupService.requireMember(me, groupId);
        return settlements.findByGroupOrderByDateDescIdDesc(group).stream()
                .map(s -> new SettlementView(s.getFromMember().getDisplayName(), s.getToMember().getDisplayName(),
                        s.getAmount(), s.getDate()))
                .toList();
    }

    /** The logged-in member records that they paid {@code toId}. */
    public void settle(User me, Long groupId, Long toId, String rawAmount) {
        ExpenseGroup group = groupService.requireMember(me, groupId);
        long amount = parsePositive(rawAmount);
        User to = group.getMembers().stream()
                .filter(member -> member.getId().equals(toId))
                .findFirst()
                .orElseThrow(() -> new InvalidSettlementException("error.settlement.payee"));
        if (to.getId().equals(me.getId())) {
            throw new InvalidSettlementException("error.settlement.self");
        }
        settlements.save(new Settlement(group, groupService.managed(me), to, amount, LocalDate.now()));
    }

    private static long parsePositive(String rawAmount) {
        try {
            long amount = Long.parseLong(rawAmount == null ? "" : rawAmount.trim());
            if (amount > 0) {
                return amount;
            }
        } catch (NumberFormatException ignored) {
            // fall through to the shared error below
        }
        throw new InvalidSettlementException("error.settlement.amount");
    }
}
