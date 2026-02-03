package com.example.banking.service;

import org.springframework.stereotype.Service;
import com.example.banking.model.*;
import com.example.banking.repository.InMemoryRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class AccountService {

	private final InMemoryRepository repo;

	public AccountService(InMemoryRepository repo) {
		this.repo = repo;
	}

	public Account createAccountForUser(User user) {
		String acctId = "ACC-" + user.getId().substring(0, 6);
		Account a = new Account(acctId, user.getId());
		return repo.saveAccount(a);
	}

	public Optional<Account> deposit(String accountId, BigDecimal amount, String desc) {
		if (amount.compareTo(BigDecimal.ZERO) <= 0)
			throw new IllegalArgumentException("Amount must be > 0");
		Optional<Account> opt = repo.findAccount(accountId);
		if (opt.isEmpty())
			return Optional.empty();
		Account a = opt.get();
		a.setBalance(a.getBalance().add(amount));
		Transaction t = new Transaction(Transaction.Type.DEPOSIT, amount, desc);
		a.getTransactions().add(t);
		repo.saveAccount(a);
		return Optional.of(a);
	}

	public Optional<Account> withdraw(String accountId, BigDecimal amount, String desc) {
		if (amount.compareTo(BigDecimal.ZERO) <= 0)
			throw new IllegalArgumentException("Amount must be > 0");
		Optional<Account> opt = repo.findAccount(accountId);
		if (opt.isEmpty())
			return Optional.empty();
		Account a = opt.get();
		if (a.getBalance().compareTo(amount) < 0)
			throw new IllegalStateException("Insufficient funds");
		a.setBalance(a.getBalance().subtract(amount));
		Transaction t = new Transaction(Transaction.Type.WITHDRAWAL, amount, desc);
		a.getTransactions().add(t);
		repo.saveAccount(a);
		return Optional.of(a);
	}

	public List<Transaction> history(String accountId) {
		return repo.findTransactions(accountId);
	}
}
