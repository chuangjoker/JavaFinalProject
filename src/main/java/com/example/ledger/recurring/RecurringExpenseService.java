package com.example.ledger.recurring;

import com.example.ledger.expense.SharedExpenseService;
import com.example.ledger.expense.SplitForm;
import com.example.ledger.expense.SplitSupport;
import com.example.ledger.group.ExpenseGroup;
import com.example.ledger.group.GroupService;
import com.example.ledger.recurring.RecurringViews.RecurringView;
import com.example.ledger.user.User;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class RecurringExpenseService {

    private static final Logger log = LoggerFactory.getLogger(RecurringExpenseService.class);

    private final RecurringExpenseRepository recurring;
    private final GroupService groupService;
    private final SharedExpenseService expenseService;
    private final TransactionTemplate transaction;
    private final Clock clock;

    public RecurringExpenseService(RecurringExpenseRepository recurring, GroupService groupService,
                                   SharedExpenseService expenseService, PlatformTransactionManager txManager,
                                   Clock clock) {
        this.clock = clock;
        this.recurring = recurring;
        this.groupService = groupService;
        this.expenseService = expenseService;
        this.transaction = new TransactionTemplate(txManager);
    }

    public RecurringExpense create(User me, Long groupId, RecurringForm form) {
        ExpenseGroup group = requireHousehold(me, groupId);
        expenseService.validate(group, form);
        RecurringExpense template = new RecurringExpense(group, groupService.managed(me));
        apply(template, group, form);
        RecurringExpense saved = recurring.save(template);
        // Do not make people wait for tomorrow's run to see what is already due (e.g. this month's rent).
        generateFor(saved.getId(), LocalDate.now(clock));
        return saved;
    }

    public void update(User me, Long groupId, Long id, RecurringForm form) {
        ExpenseGroup group = requireHousehold(me, groupId);
        expenseService.validate(group, form);
        apply(changeable(me, group, id), group, form);
    }

    public void delete(User me, Long groupId, Long id) {
        ExpenseGroup group = requireHousehold(me, groupId);
        recurring.delete(changeable(me, group, id));
    }

    @Transactional(readOnly = true)
    public RecurringForm formFor(User me, Long groupId, Long id) {
        ExpenseGroup group = requireHousehold(me, groupId);
        RecurringExpense template = changeable(me, group, id);
        RecurringForm form = new RecurringForm();
        fill(form, template, template.getStartDate());
        form.setDayOfMonth(template.getDayOfMonth());
        return form;
    }

    @Transactional(readOnly = true)
    public List<RecurringView> listFor(User me, Long groupId) {
        ExpenseGroup group = requireHousehold(me, groupId);
        return recurring.findByGroupOrderByIdAsc(group).stream()
                .map(t -> new RecurringView(t.getId(), t.getDescription(), t.getTotalAmount(), t.getDayOfMonth(),
                        t.getPayer().getDisplayName(), t.getSplitType().getMessageKey(),
                        t.getParticipants().stream().map(p -> p.getMember().getDisplayName()).toList(),
                        t.getStartDate(), t.canBeChangedBy(me)))
                .toList();
    }

    /**
     * Creates the shared expenses that are due on or before {@code today}, catching up on missed months.
     * Safe to run as often as you like: a due date that already produced an expense is skipped.
     * Each template runs in its own transaction so one broken template cannot block the others.
     */
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void generateDueToday() {
        generateDue(LocalDate.now(clock));
    }

    /** Same as {@link #generateDueToday()} for a chosen day. */
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void generateDue(LocalDate today) {
        for (Long id : recurring.findAll().stream().map(RecurringExpense::getId).toList()) {
            try {
                transaction.executeWithoutResult(status -> generateFor(id, today));
            } catch (RuntimeException e) {
                log.error("Could not generate expenses for recurring expense {}", id, e);
            }
        }
    }

    private void generateFor(Long id, LocalDate today) {
        RecurringExpense template = recurring.findById(id).orElse(null);
        if (template == null) {
            return;
        }
        List<LocalDate> dueDates = RecurrenceSchedule.dueDates(template.getStartDate(), template.getDayOfMonth(),
                template.getLastGeneratedDate(), today);
        for (LocalDate dueDate : dueDates) {
            SplitForm form = new SplitForm();
            fill(form, template, dueDate);
            expenseService.create(template.getCreatedBy(), template.getGroup().getId(), form);
            template.markGenerated(dueDate);
        }
    }

    private void apply(RecurringExpense template, ExpenseGroup group, RecurringForm form) {
        template.describe(form.getDescription().trim(), form.getAmount(), form.getDayOfMonth(),
                SplitSupport.memberOf(group, form.getPayerId()), form.getSplitType(), form.getDate());
        List<RecurringParticipant> participants = new ArrayList<>();
        for (Long memberId : form.getParticipantIds()) {
            BigDecimal input = form.getValues().get(memberId);
            participants.add(new RecurringParticipant(template, SplitSupport.memberOf(group, memberId), input));
        }
        template.replaceParticipants(participants);
    }

    /** Copies a template into a split form for the given date. */
    private static void fill(SplitForm form, RecurringExpense template, LocalDate date) {
        form.setDescription(template.getDescription());
        form.setDate(date);
        form.setAmount(template.getTotalAmount());
        form.setPayerId(template.getPayer().getId());
        form.setSplitType(template.getSplitType());
        template.getParticipants().stream()
                .sorted(Comparator.comparing(p -> p.getMember().getId()))
                .forEach(p -> {
                    form.getParticipantIds().add(p.getMember().getId());
                    if (p.getInputValue() != null) {
                        form.getValues().put(p.getMember().getId(), SplitSupport.tidy(p.getInputValue()));
                    }
                });
    }

    /** @throws ResponseStatusException 404 unless this is a household group the user belongs to */
    @Transactional(readOnly = true)
    public void assertHousehold(User me, Long groupId) {
        requireHousehold(me, groupId);
    }

    private ExpenseGroup requireHousehold(User me, Long groupId) {
        ExpenseGroup group = groupService.requireMember(me, groupId);
        if (!group.isHousehold()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return group;
    }

    private RecurringExpense changeable(User me, ExpenseGroup group, Long id) {
        RecurringExpense template = recurring.findByIdAndGroup(id, group)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!template.canBeChangedBy(me)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return template;
    }
}
