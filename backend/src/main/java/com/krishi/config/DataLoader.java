package com.krishi.config;

import com.krishi.model.User;
import com.krishi.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    @Autowired
    private UserService userService;

    @Override
    public void run(String... args) throws Exception {
        // Create default admin user
        if (userService.findByUsername("admin").isEmpty()) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword("admin123"); // Will be encoded
            admin.setEmail("admin@krishi.com");
            admin.setFullName("System Admin");
            admin.setRole(User.Role.ADMIN);
            admin.setVerified(true);
            userService.registerUser(admin);
        }

        // Create default farmer user for demo login
        if (userService.findByUsername("user").isEmpty()) {
            User user = new User();
            user.setUsername("user");
            user.setPassword("user123"); // Will be encoded
            user.setEmail("user@krishi.com");
            user.setFullName("Demo User");
            user.setRole(User.Role.FARMER);
            user.setVerified(true);
            userService.registerUser(user);
        }
    }
}