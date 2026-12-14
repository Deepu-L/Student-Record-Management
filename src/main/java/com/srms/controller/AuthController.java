package com.srms.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Handles root redirection and the custom Admin Login page.
 */
@Controller
public class AuthController {

    @GetMapping("/")
    public String homeRedirect() {
        return "redirect:/dashboard";
    }

    @GetMapping("/login")
    public String showLoginPage() {
        return "login";
    }
}
