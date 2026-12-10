package com.example.ledger.web;

import com.example.ledger.user.CurrentUser;
import com.example.ledger.user.User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home(@CurrentUser User me, Model model) {
        model.addAttribute("displayName", me.getDisplayName());
        model.addAttribute("email", me.getEmail());
        model.addAttribute("initial", initialOf(me));
        return "home";
    }

    private static String initialOf(User user) {
        String name = user.getDisplayName() == null || user.getDisplayName().isBlank()
                ? user.getEmail() : user.getDisplayName().trim();
        return name.substring(0, name.offsetByCodePoints(0, 1)).toUpperCase();
    }
}
