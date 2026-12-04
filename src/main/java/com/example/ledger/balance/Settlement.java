package com.example.ledger.balance;

import com.example.ledger.group.ExpenseGroup;
import com.example.ledger.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.time.LocalDate;

/** A repayment: one member paid another to reduce what they owe. */
@Entity
public class Settlement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "group_id")
    private ExpenseGroup group;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "from_member_id")
    private User fromMember;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "to_member_id")
    private User toMember;

    /** Whole TWD, always positive. */
    @Column(nullable = false)
    private long amount;

    @Column(nullable = false)
    private LocalDate date;

    protected Settlement() {
    }

    public Settlement(ExpenseGroup group, User fromMember, User toMember, long amount, LocalDate date) {
        this.group = group;
        this.fromMember = fromMember;
        this.toMember = toMember;
        this.amount = amount;
        this.date = date;
    }

    public Long getId() {
        return id;
    }

    public ExpenseGroup getGroup() {
        return group;
    }

    public User getFromMember() {
        return fromMember;
    }

    public User getToMember() {
        return toMember;
    }

    public long getAmount() {
        return amount;
    }

    public LocalDate getDate() {
        return date;
    }
}
