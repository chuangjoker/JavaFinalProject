package com.example.ledger.personal;

import com.example.ledger.user.User;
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
import java.time.LocalDate;

@Entity
public class PersonalEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id")
    private User owner;

    @Column(nullable = false)
    private LocalDate date;

    /** Amount in whole TWD. */
    @Column(nullable = false)
    private long amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EntryType type;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id")
    private Category category;

    private String note;

    protected PersonalEntry() {
    }

    public PersonalEntry(User owner, LocalDate date, long amount, EntryType type, Category category, String note) {
        this.owner = owner;
        this.date = date;
        this.amount = amount;
        this.type = type;
        this.category = category;
        this.note = note;
    }

    public void update(LocalDate date, long amount, EntryType type, Category category, String note) {
        this.date = date;
        this.amount = amount;
        this.type = type;
        this.category = category;
        this.note = note;
    }

    public Long getId() {
        return id;
    }

    public User getOwner() {
        return owner;
    }

    public LocalDate getDate() {
        return date;
    }

    public long getAmount() {
        return amount;
    }

    public EntryType getType() {
        return type;
    }

    public Category getCategory() {
        return category;
    }

    public String getNote() {
        return note;
    }
}
