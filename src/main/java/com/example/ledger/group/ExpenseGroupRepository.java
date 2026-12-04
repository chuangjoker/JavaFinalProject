package com.example.ledger.group;

import com.example.ledger.user.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExpenseGroupRepository extends JpaRepository<ExpenseGroup, Long> {

    Optional<ExpenseGroup> findByInviteCode(String inviteCode);

    boolean existsByInviteCode(String inviteCode);

    List<ExpenseGroup> findByMembersContainingOrderByNameAsc(User member);
}
