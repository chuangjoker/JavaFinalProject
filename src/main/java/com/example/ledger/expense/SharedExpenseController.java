package com.example.ledger.expense;

import com.example.ledger.group.GroupService;
import com.example.ledger.group.GroupViews.GroupView;
import com.example.ledger.group.GroupViews.MemberView;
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

@Controller
public class SharedExpenseController {

    private final SharedExpenseService expenseService;
    private final GroupService groupService;

    public SharedExpenseController(SharedExpenseService expenseService, GroupService groupService) {
        this.expenseService = expenseService;
        this.groupService = groupService;
    }

    @GetMapping("/groups/{groupId}/expenses/new")
    public String newForm(@CurrentUser User me, @PathVariable Long groupId, Model model) {
        GroupView group = groupService.view(me, groupId);
        SplitForm form = new SplitForm();
        form.setPayerId(me.getId());
        group.members().forEach(member -> form.getParticipantIds().add(member.id()));
        return formView(group, form, null, model);
    }

    @PostMapping("/groups/{groupId}/expenses")
    public String create(@CurrentUser User me, @PathVariable Long groupId,
                         @Valid @ModelAttribute("form") SplitForm form, BindingResult result, Model model) {
        GroupView group = groupService.view(me, groupId);
        if (!result.hasErrors()) {
            try {
                expenseService.create(me, groupId, form);
                return "redirect:/groups/" + groupId;
            } catch (InvalidSplitException e) {
                result.reject("invalidSplit", e.getMessage());
            }
        }
        return formView(group, form, null, model);
    }

    @GetMapping("/groups/{groupId}/expenses/{expenseId}/edit")
    public String editForm(@CurrentUser User me, @PathVariable Long groupId, @PathVariable Long expenseId,
                           Model model) {
        GroupView group = groupService.view(me, groupId);
        return formView(group, expenseService.formFor(me, groupId, expenseId), expenseId, model);
    }

    @PostMapping("/groups/{groupId}/expenses/{expenseId}")
    public String update(@CurrentUser User me, @PathVariable Long groupId, @PathVariable Long expenseId,
                         @Valid @ModelAttribute("form") SplitForm form, BindingResult result, Model model) {
        GroupView group = groupService.view(me, groupId);
        if (!result.hasErrors()) {
            try {
                expenseService.update(me, groupId, expenseId, form);
                return "redirect:/groups/" + groupId;
            } catch (InvalidSplitException e) {
                result.reject("invalidSplit", e.getMessage());
            }
        }
        return formView(group, form, expenseId, model);
    }

    @PostMapping("/groups/{groupId}/expenses/{expenseId}/delete")
    public String delete(@CurrentUser User me, @PathVariable Long groupId, @PathVariable Long expenseId) {
        expenseService.delete(me, groupId, expenseId);
        return "redirect:/groups/" + groupId;
    }

    private String formView(GroupView group, SplitForm form, Long expenseId, Model model) {
        model.addAttribute("group", group);
        model.addAttribute("form", form);
        model.addAttribute("expenseId", expenseId);
        model.addAttribute("splitTypes", SplitType.values());
        model.addAttribute("members", group.members().stream().map(MemberView::id).toList());
        return "expense-form";
    }
}
