package com.example.ledger.group;

import com.example.ledger.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.LinkedHashSet;
import java.util.Set;

/** A Group in the glossary. Named ExpenseGroup because GROUP is a reserved word in SQL. */
@Entity
@Table(name = "expense_group")
public class ExpenseGroup {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String inviteCode;

    /** True for a Household Group, which can have Recurring Expenses. */
    @Column(nullable = false)
    private boolean household;

    /** When on, the group's balances are shown rearranged into the fewest payments. */
    @Column(nullable = false, columnDefinition = "boolean not null default false")
    private boolean simplifyDebts;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "group_member",
            joinColumns = @JoinColumn(name = "group_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id"))
    private Set<User> members = new LinkedHashSet<>();

    protected ExpenseGroup() {
    }

    public ExpenseGroup(String name, String inviteCode, boolean household, User createdBy) {
        this.name = name;
        this.inviteCode = inviteCode;
        this.household = household;
        this.createdBy = createdBy;
        this.members.add(createdBy);
    }

    public boolean hasMember(User user) {
        return members.stream().anyMatch(member -> member.getId().equals(user.getId()));
    }

    public void addMember(User user) {
        if (!hasMember(user)) {
            members.add(user);
        }
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getInviteCode() {
        return inviteCode;
    }

    public boolean isHousehold() {
        return household;
    }

    public boolean isSimplifyDebts() {
        return simplifyDebts;
    }

    public void setSimplifyDebts(boolean simplifyDebts) {
        this.simplifyDebts = simplifyDebts;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public Set<User> getMembers() {
        return members;
    }
}
