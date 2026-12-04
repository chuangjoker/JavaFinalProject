package com.example.ledger.balance;

import com.example.ledger.user.CurrentUser;
import com.example.ledger.user.User;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class SettlementController {

    private final BalanceService balanceService;

    public SettlementController(BalanceService balanceService) {
        this.balanceService = balanceService;
    }

    @PostMapping("/groups/{groupId}/settlements")
    public String settle(@CurrentUser User me, @PathVariable Long groupId,
                         @RequestParam(required = false) Long toId,
                         @RequestParam(required = false) String amount,
                         RedirectAttributes redirect) {
        try {
            balanceService.settle(me, groupId, toId, amount);
        } catch (InvalidSettlementException e) {
            redirect.addFlashAttribute("settleError", e.getMessage());
        }
        return "redirect:/groups/" + groupId;
    }
}
