package com.example.ledger.recurring;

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

/** One member a recurring expense is split with, and what was typed in for them (amount or percentage). */
@Entity
public class RecurringParticipant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recurring_id")
    private RecurringExpense recurring;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id")
    private User member;

    @Column(precision = 12, scale = 2)
    private BigDecimal inputValue;

    protected RecurringParticipant() {
    }

    RecurringParticipant(RecurringExpense recurring, User member, BigDecimal inputValue) {
        this.recurring = recurring;
        this.member = member;
        this.inputValue = inputValue;
    }

    public User getMember() {
        return member;
    }

    public BigDecimal getInputValue() {
        return inputValue;
    }
}
