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
public class CategoryController {

    private final CategoryService categoryService;
    private final UserService userService;

    public CategoryController(CategoryService categoryService, UserService userService) {
        this.categoryService = categoryService;
        this.userService = userService;
    }

    @GetMapping("/categories")
    public String list(Principal principal, Model model) {
        User me = userService.requireByEmail(principal.getName());
        model.addAttribute("categories", categoryService.listFor(me));
        model.addAttribute("form", new CategoryForm());
        return "categories";
    }

    @PostMapping("/categories")
    public String create(@Valid @ModelAttribute("form") CategoryForm form, BindingResult result,
                         Principal principal, Model model) {
        User me = userService.requireByEmail(principal.getName());
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.listFor(me));
            return "categories";
        }
        try {
            categoryService.create(me, form.getName());
        } catch (DuplicateCategoryException e) {
            result.rejectValue("name", "duplicate", "已有這個分類");
            model.addAttribute("categories", categoryService.listFor(me));
            return "categories";
        }
        return "redirect:/categories";
    }

    @PostMapping("/categories/{id}/delete")
    public String delete(@PathVariable Long id, Principal principal, Model model) {
        User me = userService.requireByEmail(principal.getName());
        try {
            categoryService.delete(me, id);
        } catch (CategoryInUseException e) {
            model.addAttribute("deleteError", "這個分類還有 " + e.getEntryCount() + " 筆帳目在使用,無法刪除");
            model.addAttribute("categories", categoryService.listFor(me));
            model.addAttribute("form", new CategoryForm());
            return "categories";
        }
        return "redirect:/categories";
    }
}
