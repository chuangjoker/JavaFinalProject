package com.example.ledger.group;

import com.example.ledger.group.GroupViews.GroupSummary;
import com.example.ledger.group.GroupViews.GroupView;
import com.example.ledger.group.GroupViews.MemberView;
import com.example.ledger.user.User;
import com.example.ledger.user.UserRepository;
import java.security.SecureRandom;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class GroupService {

    private static final String CODE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int CODE_LENGTH = 8;

    private final ExpenseGroupRepository groups;
    private final UserRepository users;
    private final SecureRandom random = new SecureRandom();

    public GroupService(ExpenseGroupRepository groups, UserRepository users) {
        this.groups = groups;
        this.users = users;
    }

    public ExpenseGroup create(User creator, String name, boolean household) {
        return groups.save(new ExpenseGroup(name.trim(), newInviteCode(), household, creator));
    }

    public ExpenseGroup join(User user, String code) {
        ExpenseGroup group = groups.findByInviteCode(code.trim().toUpperCase())
                .orElseThrow(InvalidInviteCodeException::new);
        group.addMember(user);
        return group;
    }

    /** Returns the group if the user belongs to it; anyone else is told it does not exist. */
    public ExpenseGroup requireMember(User user, Long groupId) {
        ExpenseGroup group = groups.findById(groupId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!group.hasMember(user)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return group;
    }

    /** Any member may switch the group's simplify-debts setting on or off. */
    public void setSimplifyDebts(User user, Long groupId, boolean enabled) {
        requireMember(user, groupId).setSimplifyDebts(enabled);
    }

    /** Reloads a user inside the current transaction so it can be attached to new rows. */
    public User managed(User user) {
        return users.getReferenceById(user.getId());
    }

    @Transactional(readOnly = true)
    public List<GroupSummary> listFor(User user) {
        return groups.findByMembersContainingOrderByNameAsc(user).stream()
                .map(group -> new GroupSummary(group.getId(), group.getName(), group.isHousehold(),
                        group.getMembers().size()))
                .toList();
    }

    @Transactional(readOnly = true)
    public GroupView view(User user, Long groupId) {
        ExpenseGroup group = requireMember(user, groupId);
        List<MemberView> members = group.getMembers().stream()
                .map(member -> new MemberView(member.getId(), member.getDisplayName()))
                .toList();
        return new GroupView(group.getId(), group.getName(), group.isHousehold(), group.getInviteCode(),
                group.isSimplifyDebts(), members);
    }

    private String newInviteCode() {
        String code;
        do {
            StringBuilder builder = new StringBuilder(CODE_LENGTH);
            for (int i = 0; i < CODE_LENGTH; i++) {
                builder.append(CODE_ALPHABET.charAt(random.nextInt(CODE_ALPHABET.length())));
            }
            code = builder.toString();
        } while (groups.existsByInviteCode(code));
        return code;
    }
}
