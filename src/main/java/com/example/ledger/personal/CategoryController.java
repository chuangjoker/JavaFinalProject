package com.example.ledger.personal;

import com.example.ledger.user.User;
import com.example.ledger.user.CurrentUser;
import jakarta.validation.Valid;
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

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping("/categories")
    public String list(@CurrentUser User me, Model model) {
        model.addAttribute("categories", categoryService.listFor(me));
        model.addAttribute("form", new CategoryForm());
        return "categories";
    }

    @PostMapping("/categories")
    public String create(@Valid @ModelAttribute("form") CategoryForm form, BindingResult result,
                         @CurrentUser User me, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.listFor(me));
            return "categories";
        }
        try {
            categoryService.create(me, form.getName());
        } catch (DuplicateCategoryException e) {
            result.rejectValue("name", "error.category.duplicate", "error.category.duplicate");
            model.addAttribute("categories", categoryService.listFor(me));
            return "categories";
        }
        return "redirect:/categories";
    }

    @PostMapping("/categories/{id}/delete")
    public String delete(@PathVariable Long id, @CurrentUser User me, Model model) {
        try {
            categoryService.delete(me, id);
        } catch (CategoryInUseException e) {
            model.addAttribute("deleteErrorCount", e.getEntryCount());
            model.addAttribute("categories", categoryService.listFor(me));
            model.addAttribute("form", new CategoryForm());
            return "categories";
        }
        return "redirect:/categories";
    }
}
