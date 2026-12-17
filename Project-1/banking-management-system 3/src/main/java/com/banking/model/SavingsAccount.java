package com.banking.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class SavingsAccount extends Account {
//String constant to represent the type of account
    public static final String TYPE = "Savings";
//constructpr for saving account.
    public SavingsAccount(long accountNumber, int customerId, BigDecimal balance, LocalDate createdDate) {
        super(accountNumber, customerId, TYPE, balance, createdDate);
    }
//Override methods to provide specific behavior for savings accounts, such as minimum balance and description
    @Override
    public BigDecimal getMinimumBalance() {
        return BigDecimal.ZERO;
    }
//override method to provide specific behavior for savings accounts
    @Override
    public String getDescription() {
        return "Savings account (no overdraft)";
    }
}
