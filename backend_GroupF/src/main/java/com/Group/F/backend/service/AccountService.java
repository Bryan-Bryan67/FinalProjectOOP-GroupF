package com.Group.F.backend.service;

import com.Group.F.backend.model.Account;
import com.Group.F.backend.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class AccountService {

    @Autowired
    private AccountRepository accountRepository;

    public Account register(String username, String password) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty");
        }
        String cleanUsername = username.trim();
        if (accountRepository.existsByUsername(cleanUsername)) {
            throw new IllegalStateException("Username '" + cleanUsername + "' is already taken");
        }
        return accountRepository.save(new Account(cleanUsername, password));
    }

    public Account login(String username, String password) {
        if (username == null || password == null) {
            throw new IllegalArgumentException("Username and password are required");
        }
        Account account = accountRepository.findByUsername(username.trim())
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
        if (!account.getPassword().equals(password)) {
            throw new IllegalArgumentException("Invalid password");
        }
        return account;
    }

    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    public Optional<Account> getByUsername(String username) {
        return accountRepository.findByUsername(username);
    }

    public Optional<Account> getById(UUID accountId) {
        return accountRepository.findById(accountId);
    }
}
