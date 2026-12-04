package com.example.ledger.report;

import com.example.ledger.expense.ExpenseShareRepository;
import com.example.ledger.personal.PersonalEntryRepository;
import com.example.ledger.user.User;
import java.time.YearMonth;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class MonthlyReportService {

    private final PersonalEntryRepository entries;
    private final ExpenseShareRepository shares;

    public MonthlyReportService(PersonalEntryRepository entries, ExpenseShareRepository shares) {
        this.entries = entries;
        this.shares = shares;
    }

    public MonthlyReport reportFor(User me, YearMonth month) {
        List<EntryLine> lines = entries.findByOwnerAndDateBetween(me, month.atDay(1), month.atEndOfMonth()).stream()
                .map(entry -> new EntryLine(entry.getCategory().getName(), entry.getType(), entry.getAmount()))
                .toList();
        long sharedTotal = shares.totalForMember(me, month.atDay(1), month.atEndOfMonth());
        return ReportBuilder.build(month, lines, sharedTotal);
    }
}
