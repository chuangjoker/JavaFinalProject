package com.example.ledger.expense;

import com.example.ledger.user.User;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ExpenseShareRepository extends JpaRepository<ExpenseShare, Long> {

    /** What a member owes across all shared expenses dated within the range (inclusive). */
    @Query("select coalesce(sum(s.amount), 0) from ExpenseShare s "
            + "where s.member = :member and s.expense.date between :from and :to")
    long totalForMember(@Param("member") User member, @Param("from") LocalDate from, @Param("to") LocalDate to);
}
