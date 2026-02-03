package com.example.banking.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public class Transaction {
	public enum Type {
		DEPOSIT, WITHDRAWAL
	}

	private final String id = UUID.randomUUID().toString();
	private final Type type;
	private final BigDecimal amount;
	private final Instant timestamp = Instant.now();
	private final String description;

	public Transaction(Type type, BigDecimal amount, String description) {
		this.type = type;
		this.amount = amount;
		this.description = description;
	}

	public String getId() {
		return id;
	}

	public Type getType() {
		return type;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public Instant getTimestamp() {
		return timestamp;
	}

	public String getDescription() {
		return description;
	}
}
