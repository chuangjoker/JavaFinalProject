package com.example.ledger.group;

import com.example.ledger.balance.BalanceService;
import com.example.ledger.expense.SharedExpenseService;
import com.example.ledger.user.CurrentUser;
import com.example.ledger.user.User;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class GroupController {

    private final GroupService groupService;
    private final SharedExpenseService expenseService;
    private final BalanceService balanceService;

    public GroupController(GroupService groupService, SharedExpenseService expenseService,
                           BalanceService balanceService) {
        this.groupService = groupService;
        this.expenseService = expenseService;
        this.balanceService = balanceService;
    }

    @GetMapping("/groups")
    public String list(@CurrentUser User me, Model model) {
        model.addAttribute("form", new GroupForm());
        return listView(me, model);
    }

    @PostMapping("/groups")
    public String create(@CurrentUser User me, @Valid @ModelAttribute("form") GroupForm form,
                         BindingResult result, Model model) {
        if (result.hasErrors()) {
            return listView(me, model);
        }
        ExpenseGroup group = groupService.create(me, form.getName(), form.isHousehold());
        return "redirect:/groups/" + group.getId();
    }

    @PostMapping("/groups/join")
    public String join(@CurrentUser User me, @RequestParam String code, Model model) {
        try {
            ExpenseGroup group = groupService.join(me, code);
            return "redirect:/groups/" + group.getId();
        } catch (InvalidInviteCodeException e) {
            model.addAttribute("form", new GroupForm());
            model.addAttribute("joinError", "error.invite.invalid");
            return listView(me, model);
        }
    }

    @GetMapping("/groups/{id}")
    public String detail(@CurrentUser User me, @PathVariable Long id, Model model) {
        model.addAttribute("group", groupService.view(me, id));
        model.addAttribute("expenses", expenseService.listFor(me, id));
        model.addAttribute("balances", balanceService.balancesFor(me, id));
        model.addAttribute("settlements", balanceService.settlementsFor(me, id));
        model.addAttribute("meId", me.getId());
        return "group-detail";
    }

    @PostMapping("/groups/{id}/simplify-debts")
    public String simplifyDebts(@CurrentUser User me, @PathVariable Long id, @RequestParam boolean enabled) {
        groupService.setSimplifyDebts(me, id, enabled);
        return "redirect:/groups/" + id;
    }

    private String listView(User me, Model model) {
        model.addAttribute("groups", groupService.listFor(me));
        return "groups";
    }
}
