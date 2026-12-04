package com.example.ledger.expense;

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
import jakarta.persistence.OrderBy;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
public class SharedExpense {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "group_id")
    private ExpenseGroup group;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private LocalDate date;

    /** Total in whole TWD. */
    @Column(nullable = false)
    private long totalAmount;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "payer_id")
    private User payer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SplitType splitType;

    @OneToMany(mappedBy = "expense", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("member.id ASC")
    private List<ExpenseShare> shares = new ArrayList<>();

    protected SharedExpense() {
    }

    public SharedExpense(ExpenseGroup group, User createdBy) {
        this.group = group;
        this.createdBy = createdBy;
    }

    public void describe(String description, LocalDate date, long totalAmount, User payer, SplitType splitType) {
        this.description = description;
        this.date = date;
        this.totalAmount = totalAmount;
        this.payer = payer;
        this.splitType = splitType;
    }

    public void replaceShares(List<ExpenseShare> newShares) {
        shares.clear();
        shares.addAll(newShares);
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

    public LocalDate getDate() {
        return date;
    }

    public long getTotalAmount() {
        return totalAmount;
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

    public List<ExpenseShare> getShares() {
        return shares;
    }
}
