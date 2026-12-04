package com.example.ledger.personal;

import com.example.ledger.user.User;
import com.example.ledger.user.UserService;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class PersonalEntryController {

    private final PersonalEntryService entryService;
    private final CategoryService categoryService;
    private final UserService userService;

    public PersonalEntryController(PersonalEntryService entryService, CategoryService categoryService,
                                   UserService userService) {
        this.entryService = entryService;
        this.categoryService = categoryService;
        this.userService = userService;
    }

    @GetMapping("/entries")
    public String list(Principal principal, Model model) {
        User me = userService.requireByEmail(principal.getName());
        model.addAttribute("form", new EntryForm());
        return listView(me, model);
    }

    @PostMapping("/entries")
    public String create(@Valid @ModelAttribute("form") EntryForm form, BindingResult result,
                         Principal principal, Model model) {
        User me = userService.requireByEmail(principal.getName());
        if (result.hasErrors()) {
            return listView(me, model);
        }
        entryService.create(me, form);
        return "redirect:/entries";
    }

    @GetMapping("/entries/{id}/edit")
    public String editForm(@PathVariable Long id, Principal principal, Model model) {
        User me = userService.requireByEmail(principal.getName());
        PersonalEntry entry = entryService.getOwned(me, id);
        EntryForm form = new EntryForm();
        form.setDate(entry.getDate());
        form.setType(entry.getType());
        form.setAmount(entry.getAmount());
        form.setCategoryId(entry.getCategory().getId());
        form.setNote(entry.getNote());
        model.addAttribute("form", form);
        return editView(id, me, model);
    }

    @PostMapping("/entries/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("form") EntryForm form,
                         BindingResult result, Principal principal, Model model) {
        User me = userService.requireByEmail(principal.getName());
        if (result.hasErrors()) {
            return editView(id, me, model);
        }
        entryService.update(me, id, form);
        return "redirect:/entries";
    }

    @PostMapping("/entries/{id}/delete")
    public String delete(@PathVariable Long id, Principal principal) {
        entryService.delete(userService.requireByEmail(principal.getName()), id);
        return "redirect:/entries";
    }

    private String editView(Long id, User me, Model model) {
        model.addAttribute("entryId", id);
        model.addAttribute("categories", categoryService.listFor(me));
        model.addAttribute("types", EntryType.values());
        return "entry-edit";
    }

    private String listView(User me, Model model) {
        model.addAttribute("entries", entryService.listFor(me));
        model.addAttribute("categories", categoryService.listFor(me));
        model.addAttribute("types", EntryType.values());
        return "entries";
    }
}
