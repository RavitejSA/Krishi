package com.krishi.controller;

import com.krishi.model.User;
import com.krishi.model.VerificationRequest;
import com.krishi.repository.VerificationRequestRepository;
import com.krishi.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/verification")
public class VerificationController {

    private final VerificationRequestRepository verificationRequestRepository;
    private final UserService userService;

    @Autowired
    public VerificationController(VerificationRequestRepository verificationRequestRepository, UserService userService) {
        this.verificationRequestRepository = verificationRequestRepository;
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<String> submitVerification(@RequestBody VerificationRequest request, Authentication authentication) {
        if (request.getName() == null || request.getName().isBlank() || request.getEmail() == null || request.getEmail().isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Name and email are required.");
        }
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Please log in to submit verification.");
        }

        String username = authentication.getName();
        request.setUsername(username);
        request.setSubmittedAt(Instant.now());
        verificationRequestRepository.save(request);

        userService.findByUsername(username).ifPresent(user -> {
            user.setFullName(request.getName());
            user.setEmail(request.getEmail());
            user.setLocation(request.getLocation());
            // Submitting a request should put the user back into the "pending verification" queue
            // until admin explicitly approves them.
            user.setVerified(false);
            userService.save(user);
        });

        return ResponseEntity.ok("Verification request submitted successfully.");
    }

    @PostMapping("/upload")
    public ResponseEntity<String> uploadIdProof(@RequestParam("file") MultipartFile file, @RequestParam String userId) {
        // Save file logic (mock for now)
        return ResponseEntity.ok("ID proof uploaded for user " + userId);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/pending")
    public ResponseEntity<List<User>> getPendingVerifications() {
        List<User> users = userService.getAllUsers().stream()
                .filter(user -> !user.isVerified())
                .toList();
        return ResponseEntity.ok(users);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/verify/{userId}")
    public ResponseEntity<String> verifyUser(@PathVariable String userId) {
        User user = userService.verifyUser(userId);
        if (user != null) {
            // Cleanup any stored verification requests for this user (optional, but avoids re-showing).
            verificationRequestRepository.findAll().stream()
                    .filter(req -> req.getUsername() != null && req.getUsername().equalsIgnoreCase(user.getUsername()))
                    .map(VerificationRequest::getId)
                    .forEach(verificationRequestRepository::deleteById);
            return ResponseEntity.ok("User verified successfully.");
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found.");
    }
}
