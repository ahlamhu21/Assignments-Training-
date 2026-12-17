package com.banking;

import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.model.Account;
import com.banking.model.Customer;
import com.banking.model.Transaction;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
//interface that defines the operations for a banking system, including customer and account management, transactions, and reporting
public interface BankOperations {

    Customer createCustomer(String name, String email, String phone) throws SQLException;

    Account createAccount(int customerId, String accountType) throws SQLException;

    Customer getCustomer(int customerId) throws SQLException;

    Account getAccount(long accountNumber) throws InvalidAccountException, SQLException;

    Account getAccount(int customerId, String accountType) throws InvalidAccountException, SQLException;

    String deposit(long accountNumber, BigDecimal amount) throws InvalidAccountException, SQLException;

    String withdraw(long accountNumber, BigDecimal amount)
            throws InvalidAccountException, InsufficientBalanceException, SQLException;

    BigDecimal getBalance(long accountNumber) throws InvalidAccountException, SQLException;

    String transfer(long fromAccount, long toAccount, BigDecimal amount)
            throws InvalidAccountException, InsufficientBalanceException, SQLException;

    List<Transaction> getTransactionHistory(long accountNumber) throws InvalidAccountException, SQLException;

    List<Transaction> getTransactionHistory(long accountNumber, String typeFilter)
            throws InvalidAccountException, SQLException;

    Map<String, BigDecimal> summarizeByType(List<Transaction> transactions);

    BigDecimal netChange(List<Transaction> transactions);
}
