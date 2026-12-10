package com.example.ledger.web;

import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * The language links point here. The locale interceptor stores the choice from {@code ?lang=}, then the
 * reader goes back to the page they came from.
 */
@Controller
public class LanguageController {

    @GetMapping("/language")
    public String change(HttpServletRequest request) {
        return "redirect:" + pageToReturnTo(request.getHeader("Referer"));
    }

    /** Only a path on this site is ever used, so the link cannot be turned into an open redirect. */
    static String pageToReturnTo(String referer) {
        if (referer == null || referer.isBlank()) {
            return "/";
        }
        try {
            URI uri = URI.create(referer);
            String path = uri.getRawPath();
            if (path == null || path.isEmpty() || !path.startsWith("/") || path.startsWith("//")
                    || path.startsWith("/language")) {
                return "/";
            }
            return uri.getRawQuery() == null ? path : path + "?" + uri.getRawQuery();
        } catch (IllegalArgumentException e) {
            return "/";
        }
    }
}
