package com.banking.exception;

import java.math.BigDecimal;

public class InsufficientBalanceException extends Exception {
//Private for serialization purposes, ensuring that the class can be serialized and deserialized consistently.
    private static final long serialVersionUID = 1L;
//constructor that takes a custom message as an argument and passes it to the superclass constructor.
    public InsufficientBalanceException(String message) {
        super(message);
    }
//constructor that takes the account number, available balance, and requested amount as arguments.
    public InsufficientBalanceException(long accountNumber, BigDecimal available, BigDecimal requested) {
        super("Insufficient balance in account " + accountNumber
                + ". Available: " + available.toPlainString()
                + ", requested: " + requested.toPlainString() + ".");
    }
}
