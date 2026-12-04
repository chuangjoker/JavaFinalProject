package com.example.ledger.expense;

import com.example.ledger.group.ExpenseGroup;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SharedExpenseRepository extends JpaRepository<SharedExpense, Long> {

    List<SharedExpense> findByGroupOrderByDateDescIdDesc(ExpenseGroup group);

    Optional<SharedExpense> findByIdAndGroup(Long id, ExpenseGroup group);
}
