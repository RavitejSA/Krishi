package com.krishi.controller;

import com.krishi.model.TransactionRecord;
import com.krishi.model.User;
import com.krishi.service.TransactionService;
import com.krishi.service.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;
    private final UserService userService;

    public TransactionController(TransactionService transactionService, UserService userService) {
        this.transactionService = transactionService;
        this.userService = userService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public List<TransactionRecord> getAllTransactions() {
        return transactionService.getAllTransactions();
    }

    @GetMapping("/my")
    public List<TransactionRecord> getMyTransactions(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return Collections.emptyList();
        }

        User user = userService.findByUsername(authentication.getName()).orElse(null);
        if (user == null) {
            return Collections.emptyList();
        }
        return transactionService.getTransactionsForUser(user);
    }
}
