package com.banking.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Transaction {
//string constants to represent different types of transactions to ensure consistency 
    public static final String DEPOSIT = "DEPOSIT";
    public static final String WITHDRAWAL = "WITHDRAWAL";
    public static final String TRANSFER_DEBIT = "TRANSFER_DEBIT";
    public static final String TRANSFER_CREDIT = "TRANSFER_CREDIT";
//private fields to store transaction details, protecting customer data and ensuring encapsulation
    private int transactionId;
    private long accountNumber;
    private String type;
    private BigDecimal amount;
    private String reference;
    private LocalDateTime date;
//Transaction constructors to initialize transaction objects with necessary details
    public Transaction(long accountNumber, String type, BigDecimal amount,
                       String reference, LocalDateTime date) {
        this.accountNumber = accountNumber;
        this.type = type;
        this.amount = amount;
        this.reference = reference;
        this.date = date;
    }

    public Transaction(int transactionId, long accountNumber, String type, BigDecimal amount,
                       String reference, LocalDateTime date) {
        this(accountNumber, type, amount, reference, date);
        this.transactionId = transactionId;
    }
//boolean methods to determine the nature of the transaction.
    public boolean isCredit() {
        return DEPOSIT.equals(type) || TRANSFER_CREDIT.equals(type);
    }
//Setters and getters for the private fields to allow controlled access and modification of transaction details
    public int getTransactionId() { return transactionId; }
    public void setTransactionId(int transactionId) { this.transactionId = transactionId; }

    public long getAccountNumber() { return accountNumber; }
    public void setAccountNumber(long accountNumber) { this.accountNumber = accountNumber; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }

    public LocalDateTime getDate() { return date; }
    public void setDate(LocalDateTime date) { this.date = date; }

    @Override
    public String toString() {
        return transactionId + " | " + date + " | " + type + " | " + amount.toPlainString() + " | " + reference;
    }
}
