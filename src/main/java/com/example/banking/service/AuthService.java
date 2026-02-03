package com.example.banking.service;

import org.springframework.stereotype.Service;
import com.example.banking.model.User;
import com.example.banking.repository.InMemoryRepository;

import java.util.Optional;

@Service
public class AuthService {

    private final InMemoryRepository repo;

    public AuthService(InMemoryRepository repo) {
        this.repo = repo;
        // create a demo user
        User demo = new User("user1", "password");
        repo.saveUser(demo);
        repo.saveAccount(new com.example.banking.model.Account("ACC-"+demo.getId().substring(0,6), demo.getId()));
    }

    public Optional<String> login(String username, String password) {
        Optional<User> opt = repo.findByUsername(username);
        if (opt.isEmpty()) return Optional.empty();
        User u = opt.get();
        if (!u.getPassword().equals(password)) return Optional.empty();
        String token = repo.createTokenForUser(u.getId());
        return Optional.of(token);
    }

    public Optional<User> findUserByToken(String token) {
        return repo.findByToken(token);
    }
}
