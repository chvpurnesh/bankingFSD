package com.example.banking.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Account {
	private final String accountId;
	private final String userId;
	private BigDecimal balance;
	private final List<Transaction> transactions = new ArrayList<>();

	public Account(String accountId, String userId) {
		this.accountId = accountId;
		this.userId = userId;
		this.balance = BigDecimal.ZERO;
	}

	public String getAccountId() {
		return accountId;
	}

	public String getUserId() {
		return userId;
	}

	public BigDecimal getBalance() {
		return balance;
	}

	public void setBalance(BigDecimal b) {
		this.balance = b;
	}

	public List<Transaction> getTransactions() {
		return transactions;
	}
}
