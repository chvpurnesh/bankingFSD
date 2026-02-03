package com.example.banking.repository;

import com.example.banking.model.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Repository;

@Repository
public class InMemoryRepository {
	private final Map<String, User> users = new ConcurrentHashMap<>();
	private final Map<String, Account> accounts = new ConcurrentHashMap<>();
	// simple token map for session demo
	private final Map<String, String> tokenToUser = new ConcurrentHashMap<>();

	public User saveUser(User u) {
		users.put(u.getId(), u);
		return u;
	}

	public Optional<User> findByUsername(String username) {
		return users.values().stream().filter(u -> u.getUsername().equals(username)).findFirst();
	}

	public Account saveAccount(Account a) {
		accounts.put(a.getAccountId(), a);
		return a;
	}

	public Optional<Account> findAccount(String accountId) {
		return Optional.ofNullable(accounts.get(accountId));
	}

	public List<Transaction> findTransactions(String accountId) {
		Account a = accounts.get(accountId);
		return a == null ? Collections.emptyList() : a.getTransactions();
	}

	public String createTokenForUser(String userId) {
		String token = UUID.randomUUID().toString();
		tokenToUser.put(token, userId);
		return token;
	}

	public Optional<User> findByToken(String token) {
		String uid = tokenToUser.get(token);
		if (uid == null)
			return Optional.empty();
		return Optional.ofNullable(users.get(uid));
	}
}
