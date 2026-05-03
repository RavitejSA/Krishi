package com.krishi.controller;

import org.springframework.stereotype.Controller;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class BrowserRedirectController {

    @GetMapping("/login")
    public String loginPage() {
        return "forward:/login.html";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "forward:/register.html";
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication) {
        if (authentication == null) {
            return "redirect:/login.html";
        }

        boolean isFarmer = authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_FARMER".equals(authority.getAuthority()));
        if (isFarmer) {
            return "forward:/seller.html";
        }

        boolean isBuyer = authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_BUYER".equals(authority.getAuthority()));
        if (isBuyer) {
            return "forward:/buyer.html";
        }

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
        if (isAdmin) {
            return "forward:/admin.html";
        }

        return "redirect:/";
    }
}
