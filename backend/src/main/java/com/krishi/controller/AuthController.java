package com.krishi.controller;

import com.krishi.model.User;
import com.krishi.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public String register(@ModelAttribute User user, RedirectAttributes redirectAttributes) {
        User savedUser = userService.registerUser(user);
        redirectAttributes.addFlashAttribute("message", "Registration successful");
        return "redirect:/login.html";
    }
}