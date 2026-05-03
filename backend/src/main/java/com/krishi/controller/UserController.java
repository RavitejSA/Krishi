package com.krishi.controller;

import com.krishi.model.User;
import com.krishi.service.DataService;
import com.krishi.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;
    private final DataService dataService;

    public UserController(UserService userService, DataService dataService) {
        this.userService = userService;
        this.dataService = dataService;
    }

    @GetMapping("/profile")
    public User getProfile(Authentication auth) {
        return userService.findByUsername(auth.getName()).orElse(null);
    }

    @PutMapping("/profile")
    public User updateProfile(@RequestBody User user, Authentication auth) {
        User existing = userService.findByUsername(auth.getName()).orElse(null);
        if (existing != null) {
            existing.setFullName(user.getFullName());
            existing.setEmail(user.getEmail());
            existing.setPhone(user.getPhone());
            existing.setCrops(user.getCrops());
            existing.setLocation(user.getLocation());
            return userService.save(existing);
        }
        return null;
    }

    @GetMapping("/dashboard")
    public Object getDashboard(Authentication auth) {
        User user = userService.findByUsername(auth.getName()).orElse(null);
        if (user != null && user.getCrops() != null) {
            return user.getCrops().stream().map(crop -> dataService.getMarketData(crop)).toList();
        }
        return dataService.getMarketData("wheat"); // Default
    }
}