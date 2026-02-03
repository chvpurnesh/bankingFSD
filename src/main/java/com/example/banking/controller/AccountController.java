package com.example.banking.controller;

import com.example.banking.model.Account;
import com.example.banking.model.Transaction;
import com.example.banking.service.AccountService;
import com.example.banking.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/account")
public class AccountController {

    private final AccountService accountService;
    private final AuthService authService;

    public AccountController(AccountService accountService,
                             AuthService authService) {
        this.accountService = accountService;
        this.authService = authService;
    }


    private Optional<String> extractToken(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return Optional.empty();
        }
        return Optional.of(authHeader.substring(7));
    }

    private boolean isAuthorized(String authHeader) {
        return extractToken(authHeader)
                .flatMap(authService::findUserByToken)
                .isPresent();
    }

    private ResponseEntity<Account> unauthorized() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(null);
    }

    
    @PostMapping("/create")
    public ResponseEntity<?> createAccount(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        return extractToken(authHeader)
                .flatMap(authService::findUserByToken)
                .map(user -> ResponseEntity.ok(
                        accountService.createAccountForUser(user)))
                .orElseGet(() -> unauthorized());
    }
    
    

    
    @PostMapping("/{accountId}/deposit")
    public ResponseEntity<?> deposit(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable String accountId,
            @RequestBody Map<String, Object> request) {

        if (!isAuthorized(authHeader)) {
            return unauthorized();
        }

        BigDecimal amount;
        try {
            amount = new BigDecimal(request.get("amount").toString());
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Invalid amount"));
        }

        String description = request.getOrDefault("description", "deposit").toString();

        return accountService.deposit(accountId, amount, description)
                .map(ResponseEntity::ok)
                .orElseGet(() ->
                        ResponseEntity.status(HttpStatus.NOT_FOUND)
                                .body(null));
    }

    
    @PostMapping("/{accountId}/withdraw")
    public ResponseEntity<?> withdraw(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable String accountId,
            @RequestBody Map<String, Object> request) {

        if (!isAuthorized(authHeader)) {
            return unauthorized();
        }

        BigDecimal amount;
        try {
            amount = new BigDecimal(request.get("amount").toString());
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Invalid amount"));
        }

        String description = request.getOrDefault("description", "withdraw").toString();

        try {
            return accountService.withdraw(accountId, amount, description)
                    .map(ResponseEntity::ok)
                    .orElseGet(() ->
                            ResponseEntity.status(HttpStatus.NOT_FOUND)
                                    .body(null));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", e.getMessage()));
        }
    }

   
    @GetMapping("/{accountId}/history")
    public ResponseEntity<?> history(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable String accountId) {

        if (!isAuthorized(authHeader)) {
            return unauthorized();
        }

        List<Transaction> transactions =
                accountService.history(accountId);

        return ResponseEntity.ok(transactions);
    }
}
