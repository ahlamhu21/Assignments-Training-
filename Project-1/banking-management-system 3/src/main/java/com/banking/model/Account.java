package com.banking.model;

import com.banking.exception.InsufficientBalanceException;

import java.math.BigDecimal;
import java.time.LocalDate;

public abstract class Account {
//private feilds to store account details
    private long accountNumber;
    private int customerId;
    private String accountType;
    private BigDecimal balance;
    private LocalDate createdDate;
//protected constructor to initialize account details
    protected Account(long accountNumber, int customerId, String accountType,
                      BigDecimal balance, LocalDate createdDate) {
        this.accountNumber = accountNumber;
        this.customerId = customerId;
        this.accountType = accountType;
        this.balance = balance;
        this.createdDate = createdDate;
    }

    public abstract BigDecimal getMinimumBalance();

    // Each account type provides its own description.
    public abstract String getDescription();

    public void validateWithdrawal(BigDecimal amount) throws InsufficientBalanceException {
        if (balance.subtract(amount).compareTo(getMinimumBalance()) < 0) {
            throw new InsufficientBalanceException(accountNumber, balance.subtract(getMinimumBalance()), amount);
        }
    }
//Setters and getters for account details
    public long getAccountNumber() { return accountNumber; }
    public void setAccountNumber(long accountNumber) { this.accountNumber = accountNumber; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public String getAccountType() { return accountType; }
    public void setAccountType(String accountType) { this.accountType = accountType; }

    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }

    public LocalDate getCreatedDate() { return createdDate; }
    public void setCreatedDate(LocalDate createdDate) { this.createdDate = createdDate; }
    
//displays account details in a formatted string
    @Override
    public String toString() {
        return accountType + " account " + accountNumber
                + " | balance: " + balance.toPlainString()
                + " | opened: " + createdDate;
    }
}
