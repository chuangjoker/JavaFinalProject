package com.example.ledger.expense;

import com.example.ledger.expense.ExpenseViews.ExpenseView;
import com.example.ledger.expense.ExpenseViews.ShareView;
import com.example.ledger.group.ExpenseGroup;
import com.example.ledger.group.GroupService;
import com.example.ledger.split.Share;
import com.example.ledger.split.SplitRule;
import com.example.ledger.user.User;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class SharedExpenseService {

    /** Message key; the controller translates it for the reader's language. */
    private static final String SPLIT_HINT = "error.split.invalid";

    private final SharedExpenseRepository expenses;
    private final GroupService groupService;

    public SharedExpenseService(SharedExpenseRepository expenses, GroupService groupService) {
        this.expenses = expenses;
        this.groupService = groupService;
    }

    public SharedExpense create(User me, Long groupId, SplitForm form) {
        ExpenseGroup group = groupService.requireMember(me, groupId);
        SharedExpense expense = new SharedExpense(group, groupService.managed(me));
        apply(expense, group, form);
        return expenses.save(expense);
    }

    public void update(User me, Long groupId, Long expenseId, SplitForm form) {
        ExpenseGroup group = groupService.requireMember(me, groupId);
        SharedExpense expense = changeable(me, group, expenseId);
        apply(expense, group, form);
    }

    public void delete(User me, Long groupId, Long expenseId) {
        ExpenseGroup group = groupService.requireMember(me, groupId);
        expenses.delete(changeable(me, group, expenseId));
    }

    @Transactional(readOnly = true)
    public SplitForm formFor(User me, Long groupId, Long expenseId) {
        ExpenseGroup group = groupService.requireMember(me, groupId);
        SharedExpense expense = changeable(me, group, expenseId);
        SplitForm form = new SplitForm();
        form.setDescription(expense.getDescription());
        form.setDate(expense.getDate());
        form.setAmount(expense.getTotalAmount());
        form.setPayerId(expense.getPayer().getId());
        form.setSplitType(expense.getSplitType());
        for (ExpenseShare share : expense.getShares()) {
            form.getParticipantIds().add(share.getMember().getId());
            if (share.getInputValue() != null) {
                form.getValues().put(share.getMember().getId(), SplitSupport.tidy(share.getInputValue()));
            }
        }
        return form;
    }

    @Transactional(readOnly = true)
    public List<ExpenseView> listFor(User me, Long groupId) {
        ExpenseGroup group = groupService.requireMember(me, groupId);
        return expenses.findByGroupOrderByDateDescIdDesc(group).stream()
                .map(expense -> new ExpenseView(expense.getId(), expense.getDescription(), expense.getDate(),
                        expense.getTotalAmount(), expense.getPayer().getDisplayName(),
                        expense.getSplitType().getMessageKey(),
                        expense.getShares().stream()
                                .map(share -> new ShareView(share.getMember().getDisplayName(), share.getAmount()))
                                .toList(),
                        expense.canBeChangedBy(me)))
                .toList();
    }

    /**
     * Checks that the payer and everyone in the split belong to the group and that the split adds up.
     *
     * @throws InvalidSplitException if not
     * @return the computed shares
     */
    @Transactional(readOnly = true)
    public List<Share> validate(ExpenseGroup group, SplitForm form) {
        SplitSupport.memberOf(group, form.getPayerId());
        List<Share> computed = computeShares(form);
        computed.forEach(share -> SplitSupport.memberOf(group, share.memberId()));
        return computed;
    }

    /** Fills a new or existing expense from the form, checking that everyone involved is a member. */
    private void apply(SharedExpense expense, ExpenseGroup group, SplitForm form) {
        User payer = SplitSupport.memberOf(group, form.getPayerId());
        List<Share> computed = validate(group, form);
        List<ExpenseShare> shares = new ArrayList<>();
        for (Share share : computed) {
            User member = SplitSupport.memberOf(group, share.memberId());
            BigDecimal input = form.getSplitType() == SplitType.EQUAL ? null : form.getValues().get(share.memberId());
            shares.add(new ExpenseShare(expense, member, share.amount(), input));
        }
        expense.describe(form.getDescription().trim(), form.getDate(), form.getAmount(), payer, form.getSplitType());
        expense.replaceShares(shares);
    }

    private List<Share> computeShares(SplitForm form) {
        try {
            SplitRule rule = SplitRuleFactory.create(form.getSplitType(), form.getParticipantIds(), form.getValues());
            return rule.split(form.getAmount());
        } catch (IllegalArgumentException e) {
            throw new InvalidSplitException(SPLIT_HINT);
        }
    }

    private SharedExpense changeable(User me, ExpenseGroup group, Long expenseId) {
        SharedExpense expense = expenses.findByIdAndGroup(expenseId, group)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!expense.canBeChangedBy(me)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return expense;
    }
}
