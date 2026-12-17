package com.banking.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class CurrentAccount extends Account {
//TYPE is a constant that represents the type of account, which is "Current" in this case.
    public static final String TYPE = "Current";
//This constructor initializes a CurrentAccount object with the specified account details
    public CurrentAccount(long accountNumber, int customerId, BigDecimal balance, LocalDate createdDate) {
        super(accountNumber, customerId, TYPE, balance, createdDate);
    }
//This method returns the minimum balance required for a CurrentAccount, which is zero in this case.
    @Override
    public BigDecimal getMinimumBalance() {
        return BigDecimal.ZERO;
    }
//displays a description of the CurrentAccount, indicating that it is a current account with no overdraft.
    @Override
    public String getDescription() {
        return "Current account (no overdraft)";
    }
}
