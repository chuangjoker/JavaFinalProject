package com.example.ledger.expense;

import com.example.ledger.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.math.BigDecimal;

@Entity
public class ExpenseShare {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "expense_id")
    private SharedExpense expense;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id")
    private User member;

    /** What this member owes, in whole TWD. */
    @Column(nullable = false)
    private long amount;

    /** What was typed in for this member (the amount or the percentage); null for an equal split. */
    @Column(precision = 12, scale = 2)
    private BigDecimal inputValue;

    protected ExpenseShare() {
    }

    ExpenseShare(SharedExpense expense, User member, long amount, BigDecimal inputValue) {
        this.expense = expense;
        this.member = member;
        this.amount = amount;
        this.inputValue = inputValue;
    }

    public Long getId() {
        return id;
    }

    public SharedExpense getExpense() {
        return expense;
    }

    public User getMember() {
        return member;
    }

    public long getAmount() {
        return amount;
    }

    public BigDecimal getInputValue() {
        return inputValue;
    }
}
