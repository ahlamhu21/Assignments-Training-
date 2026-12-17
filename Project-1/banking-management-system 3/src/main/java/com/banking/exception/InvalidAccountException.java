package com.banking.exception;

public class InvalidAccountException extends Exception {
//This private final serialVersionUID is used for serialization of the InvalidAccountException class.
    private static final long serialVersionUID = 1L;
//constructor that takes message form the super class Exception
    public InvalidAccountException(String message) {
        super(message);
    }

    public InvalidAccountException(long accountNumber) {
        super("Account " + accountNumber + " does not exist.");
    }
}
