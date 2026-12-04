package com.example.ledger.balance;

import com.example.ledger.group.ExpenseGroup;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SettlementRepository extends JpaRepository<Settlement, Long> {

    List<Settlement> findByGroupOrderByDateDescIdDesc(ExpenseGroup group);
}
