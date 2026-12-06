package com.example.ledger.group;

import java.util.List;

/** Plain read-only data for pages, built inside a transaction so templates never touch lazy entities. */
public final class GroupViews {

    private GroupViews() {
    }

    public record MemberView(long id, String displayName) {
    }

    public record GroupSummary(long id, String name, boolean household, int memberCount) {
    }

    public record GroupView(long id, String name, boolean household, String inviteCode,
                           boolean simplifyDebts, List<MemberView> members) {
    }
}
