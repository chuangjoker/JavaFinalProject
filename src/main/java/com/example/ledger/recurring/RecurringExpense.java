package com.example.ledger.recurring;

import com.example.ledger.expense.SplitType;
import com.example.ledger.group.ExpenseGroup;
import com.example.ledger.user.User;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** A template that produces one shared expense every month in a Household Group. */
@Entity
public class RecurringExpense {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "group_id")
    private ExpenseGroup group;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private long totalAmount;

    /** 1 to 31; shorter months use their last day. */
    @Column(nullable = false)
    private int dayOfMonth;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "payer_id")
    private User payer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SplitType splitType;

    @Column(nullable = false)
    private LocalDate startDate;

    /** The latest due date that already produced an expense; null until the first one. */
    private LocalDate lastGeneratedDate;

    @OneToMany(mappedBy = "recurring", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RecurringParticipant> participants = new ArrayList<>();

    protected RecurringExpense() {
    }

    public RecurringExpense(ExpenseGroup group, User createdBy) {
        this.group = group;
        this.createdBy = createdBy;
    }

    public void describe(String description, long totalAmount, int dayOfMonth, User payer, SplitType splitType,
                         LocalDate startDate) {
        this.description = description;
        this.totalAmount = totalAmount;
        this.dayOfMonth = dayOfMonth;
        this.payer = payer;
        this.splitType = splitType;
        this.startDate = startDate;
    }

    public void replaceParticipants(List<RecurringParticipant> newParticipants) {
        participants.clear();
        participants.addAll(newParticipants);
    }

    public void markGenerated(LocalDate dueDate) {
        this.lastGeneratedDate = dueDate;
    }

    public boolean canBeChangedBy(User user) {
        return createdBy.getId().equals(user.getId()) || payer.getId().equals(user.getId());
    }

    public Long getId() {
        return id;
    }

    public ExpenseGroup getGroup() {
        return group;
    }

    public String getDescription() {
        return description;
    }

    public long getTotalAmount() {
        return totalAmount;
    }

    public int getDayOfMonth() {
        return dayOfMonth;
    }

    public User getPayer() {
        return payer;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public SplitType getSplitType() {
        return splitType;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getLastGeneratedDate() {
        return lastGeneratedDate;
    }

    public List<RecurringParticipant> getParticipants() {
        return participants;
    }
}
