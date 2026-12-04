package com.example.ledger.recurring;

import com.example.ledger.group.ExpenseGroup;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecurringExpenseRepository extends JpaRepository<RecurringExpense, Long> {

    List<RecurringExpense> findByGroupOrderByIdAsc(ExpenseGroup group);

    Optional<RecurringExpense> findByIdAndGroup(Long id, ExpenseGroup group);
}
