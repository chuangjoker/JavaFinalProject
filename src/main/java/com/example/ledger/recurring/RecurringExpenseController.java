package com.example.ledger.recurring;

import com.example.ledger.expense.InvalidSplitException;
import com.example.ledger.expense.SplitType;
import com.example.ledger.group.GroupService;
import com.example.ledger.group.GroupViews.GroupView;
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
public class RecurringExpenseController {

    private final RecurringExpenseService service;
    private final GroupService groupService;

    public RecurringExpenseController(RecurringExpenseService service, GroupService groupService) {
        this.service = service;
        this.groupService = groupService;
    }

    @GetMapping("/groups/{groupId}/recurring")
    public String list(@CurrentUser User me, @PathVariable Long groupId, Model model) {
        model.addAttribute("group", groupService.view(me, groupId));
        model.addAttribute("templates", service.listFor(me, groupId));
        return "recurring";
    }

    @GetMapping("/groups/{groupId}/recurring/new")
    public String newForm(@CurrentUser User me, @PathVariable Long groupId, Model model) {
        service.assertHousehold(me, groupId);
        GroupView group = groupService.view(me, groupId);
        RecurringForm form = new RecurringForm();
        form.setPayerId(me.getId());
        group.members().forEach(member -> form.getParticipantIds().add(member.id()));
        return formView(group, form, null, model);
    }

    @PostMapping("/groups/{groupId}/recurring")
    public String create(@CurrentUser User me, @PathVariable Long groupId,
                         @Valid @ModelAttribute("form") RecurringForm form, BindingResult result, Model model) {
        service.assertHousehold(me, groupId);
        GroupView group = groupService.view(me, groupId);
        if (!result.hasErrors()) {
            try {
                service.create(me, groupId, form);
                return "redirect:/groups/" + groupId + "/recurring";
            } catch (InvalidSplitException e) {
                result.reject("invalidSplit", e.getMessage());
            }
        }
        return formView(group, form, null, model);
    }

    @GetMapping("/groups/{groupId}/recurring/{id}/edit")
    public String editForm(@CurrentUser User me, @PathVariable Long groupId, @PathVariable Long id, Model model) {
        GroupView group = groupService.view(me, groupId);
        return formView(group, service.formFor(me, groupId, id), id, model);
    }

    @PostMapping("/groups/{groupId}/recurring/{id}")
    public String update(@CurrentUser User me, @PathVariable Long groupId, @PathVariable Long id,
                         @Valid @ModelAttribute("form") RecurringForm form, BindingResult result, Model model) {
        GroupView group = groupService.view(me, groupId);
        if (!result.hasErrors()) {
            try {
                service.update(me, groupId, id, form);
                return "redirect:/groups/" + groupId + "/recurring";
            } catch (InvalidSplitException e) {
                result.reject("invalidSplit", e.getMessage());
            }
        }
        return formView(group, form, id, model);
    }

    @PostMapping("/groups/{groupId}/recurring/{id}/delete")
    public String delete(@CurrentUser User me, @PathVariable Long groupId, @PathVariable Long id) {
        service.delete(me, groupId, id);
        return "redirect:/groups/" + groupId + "/recurring";
    }

    private String formView(GroupView group, RecurringForm form, Long id, Model model) {
        model.addAttribute("group", group);
        model.addAttribute("form", form);
        model.addAttribute("templateId", id);
        model.addAttribute("splitTypes", SplitType.values());
        return "recurring-form";
    }
}
