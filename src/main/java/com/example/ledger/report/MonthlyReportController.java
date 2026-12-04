package com.example.ledger.report;

import com.example.ledger.user.CurrentUser;
import com.example.ledger.user.User;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class MonthlyReportController {

    private final MonthlyReportService reportService;

    public MonthlyReportController(MonthlyReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/reports")
    public String report(@CurrentUser User me, @RequestParam(required = false) String month, Model model) {
        YearMonth chosen = parseOrCurrent(month);
        model.addAttribute("report", reportService.reportFor(me, chosen));
        model.addAttribute("previous", chosen.minusMonths(1).toString());
        model.addAttribute("next", chosen.plusMonths(1).toString());
        return "report";
    }

    private static YearMonth parseOrCurrent(String month) {
        if (month == null) {
            return YearMonth.now();
        }
        try {
            return YearMonth.parse(month);
        } catch (DateTimeParseException e) {
            return YearMonth.now();
        }
    }
}
