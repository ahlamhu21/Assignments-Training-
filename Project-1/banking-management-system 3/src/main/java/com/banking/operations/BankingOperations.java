package com.banking.operations;

import com.banking.BankOperations;
import com.banking.database.DBConnection;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.model.Account;
import com.banking.model.CurrentAccount;
import com.banking.model.Customer;
import com.banking.model.SavingsAccount;
import com.banking.model.Transaction;
import com.banking.utility.AccountNumberGenerator;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class BankingOperations implements BankOperations {
	//final variable to hold the database connection
    private final DBConnection database;

    public BankingOperations() {
        this(new DBConnection());
    }

    // Allows a mock database in unit tests.
    public BankingOperations(DBConnection database) {
        this.database = database;
    }
//These are constants used for validation and formatting within the BankingOperations class
    private static final BigDecimal MAX_BALANCE = new BigDecimal("9999999999.99");
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE = Pattern.compile("^\\+?[0-9]{7,14}$");

    private static final String ACCOUNT_COLUMNS =
            "SELECT account_number, customer_id, account_type, balance, created_date FROM accounts ";

// method takes a ResultSet and extracts the account information to create an Account object
    @Override
    public Customer createCustomer(String name, String email, String phone) throws SQLException {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name is required.");
        }
        if (name.trim().length() > 100) {
            throw new IllegalArgumentException("Customer name must be 100 characters or fewer.");
        }
        if (email == null || !EMAIL.matcher(email.trim()).matches() || email.trim().length() > 100) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }
        if (phone == null || !PHONE.matcher(phone.trim()).matches()) {
            throw new IllegalArgumentException("Phone must be 7-14 digits, optionally starting with +.");
        }
        String cleanName = name.trim();
        String cleanEmail = email.trim().toLowerCase();
        String cleanPhone = phone.trim();

        try (Connection con = database.getConnection()) {
            if (emailExists(con, cleanEmail)) {
                throw new IllegalArgumentException("A customer with email " + cleanEmail + " already exists.");
            }
            String sql = "INSERT INTO customers (customer_name, email, phone) VALUES (?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, cleanName);
                ps.setString(2, cleanEmail);
                ps.setString(3, cleanPhone);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    keys.next();
                    return new Customer(keys.getInt(1), cleanName, cleanEmail, cleanPhone);
                }
            } catch (SQLIntegrityConstraintViolationException e) {

                throw new IllegalArgumentException("A customer with email " + cleanEmail + " already exists.");
            }
        }
    }
//This retrieves a customer's details from the database based on their customer ID
    @Override
    public Customer getCustomer(int customerId) throws SQLException {
        String sql = "SELECT c.customer_id, c.customer_name, c.email, c.phone, "
                + "a.account_number, a.account_type, a.balance, a.created_date "
                + "FROM customers c LEFT JOIN accounts a ON a.customer_id = c.customer_id "
                + "WHERE c.customer_id = ? ORDER BY a.account_number";
        try (Connection con = database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                Customer customer = null;
                while (rs.next()) {
                    if (customer == null) {
                        customer = new Customer(rs.getInt("customer_id"), rs.getString("customer_name"),
                                rs.getString("email"), rs.getString("phone"));
                    }
                    long accountNumber = rs.getLong("account_number");
                    if (!rs.wasNull()) {
                        customer.addAccount(buildAccount(accountNumber, customerId,
                                rs.getString("account_type"), rs.getBigDecimal("balance"),
                                rs.getDate("created_date").toLocalDate()));
                    }
                }
                if (customer == null) {
                    throw new IllegalArgumentException("Customer " + customerId + " does not exist.");
                }
                return customer;
            }
        }
    }

//this creates a new bank account for an existing customer
    @Override
    public Account createAccount(int customerId, String accountType) throws SQLException {
        final String type = normalizeAccountType(accountType);
        try (Connection con = database.getConnection()) {
            if (!customerExists(con, customerId)) {
                throw new IllegalArgumentException("Customer " + customerId + " does not exist.");
            }
            if (accountTypeExists(con, customerId, type)) {
                throw new IllegalArgumentException("Customer " + customerId + " already has a " + type + " account.");
            }
            String sql = "INSERT INTO accounts (account_number, customer_id, account_type, balance, created_date) "
                    + "VALUES (?, ?, ?, ?, ?)";
            LocalDate today = LocalDate.now();

            for (int attempt = 0; attempt < 3; attempt++) {
                long accountNumber = AccountNumberGenerator.generate(con);
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setLong(1, accountNumber);
                    ps.setInt(2, customerId);
                    ps.setString(3, type);
                    ps.setBigDecimal(4, BigDecimal.ZERO.setScale(2));
                    ps.setDate(5, java.sql.Date.valueOf(today));
                    ps.executeUpdate();
                    return buildAccount(accountNumber, customerId, type, BigDecimal.ZERO.setScale(2), today);
                } catch (SQLIntegrityConstraintViolationException e) {
                    // The database may reject a duplicate created by another request.
                    if (accountTypeExists(con, customerId, type)) {
                        throw new IllegalArgumentException("Customer " + customerId + " already has a " + type + " account.");
                    }
                    if (attempt == 2) {
                        throw e;
                    }
                }
            }
            throw new SQLException("Could not create account.");
        }
    }
//It retrieves an account's details from the database based on the account number
    @Override
    public Account getAccount(long accountNumber) throws InvalidAccountException, SQLException {
        try (Connection con = database.getConnection()) {
            return getAccount(con, accountNumber, false);
        }
    }
//Method retrieves an account's details based on the customer ID and account type
    @Override
    public Account getAccount(int customerId, String accountType) throws InvalidAccountException, SQLException {
        String type = normalizeAccountType(accountType);
        String sql = ACCOUNT_COLUMNS + "WHERE customer_id = ? AND account_type = ? ORDER BY account_number";
        try (Connection con = database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ps.setString(2, type);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new InvalidAccountException("Customer " + customerId + " has no " + type + " account.");
                }
                return mapAccount(rs);
            }
        }
    }

    @Override
    public BigDecimal getBalance(long accountNumber) throws InvalidAccountException, SQLException {
        return getAccount(accountNumber).getBalance();
    }


    @Override
    public String deposit(long accountNumber, BigDecimal amount) throws InvalidAccountException, SQLException {
        final BigDecimal value = validateAmount(amount);
        try (Connection con = database.getConnection()) {
            
            con.setAutoCommit(false);
            try {
                Account account = getAccount(con, accountNumber, true);
                BigDecimal newBalance = account.getBalance().add(value);
                checkWithinLimit(newBalance);
                updateBalance(con, accountNumber, newBalance);
                String reference = newReference();
                insertTransaction(con, accountNumber, Transaction.DEPOSIT, value, reference, LocalDateTime.now());
                con.commit();
                return reference;
            } catch (Exception e) {
                rollbackQuietly(con);
                throw e;
            }
        }
    }
//Withdraw method to withdraw money from a specified account. 
    //It validates the amount, checks for sufficient balance, updates the account balance, and records the transaction in the database.
    @Override
    public String withdraw(long accountNumber, BigDecimal amount)
            throws InvalidAccountException, InsufficientBalanceException, SQLException {
        final BigDecimal value = validateAmount(amount);
        try (Connection con = database.getConnection()) {
           
            con.setAutoCommit(false);
            try {
                Account account = getAccount(con, accountNumber, true);
                account.validateWithdrawal(value);
                updateBalance(con, accountNumber, account.getBalance().subtract(value));
                String reference = newReference();
                insertTransaction(con, accountNumber, Transaction.WITHDRAWAL, value, reference, LocalDateTime.now());
                con.commit();
                return reference;
            } catch (Exception e) {
                rollbackQuietly(con);
                throw e;
            }
        }
    }
//Transfer method to transfer money from one account to another.
    @Override
    public String transfer(long fromAccount, long toAccount, BigDecimal amount)
            throws InvalidAccountException, InsufficientBalanceException, SQLException {
        final BigDecimal value = validateAmount(amount);
        if (fromAccount == toAccount) {
            throw new IllegalArgumentException("Sender and receiver accounts must be different.");
        }

        try (Connection con = database.getConnection()) {
           
            con.setAutoCommit(false);
            try {

                Account sender;
                Account receiver;
                if (fromAccount < toAccount) {
                    sender = getAccount(con, fromAccount, true);
                    receiver = getAccount(con, toAccount, true);
                } else {
                    receiver = getAccount(con, toAccount, true);
                    sender = getAccount(con, fromAccount, true);
                }
                sender.validateWithdrawal(value);
                BigDecimal receiverBalance = receiver.getBalance().add(value);
                checkWithinLimit(receiverBalance);

                updateBalance(con, fromAccount, sender.getBalance().subtract(value));
                updateBalance(con, toAccount, receiverBalance);

                String reference = newReference();
                LocalDateTime now = LocalDateTime.now();
                insertTransaction(con, fromAccount, Transaction.TRANSFER_DEBIT, value, reference, now);
                insertTransaction(con, toAccount, Transaction.TRANSFER_CREDIT, value, reference, now);
                con.commit();
                return reference;
            } catch (Exception e) {
                rollbackQuietly(con);
                throw e;
            }
        }
    }

//Transaction history method retrieves the transaction history for a specified account, with an optional filter for transaction type
    @Override
    public List<Transaction> getTransactionHistory(long accountNumber) throws InvalidAccountException, SQLException {
        String sql = "SELECT transaction_id, account_number, transaction_type, amount, "
                + "transaction_reference, transaction_date FROM transactions "
                + "WHERE account_number = ? ORDER BY transaction_date DESC, transaction_id DESC";
        try (Connection con = database.getConnection()) {
            getAccount(con, accountNumber, false); // validates the account exists
            List<Transaction> history = new ArrayList<>();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setLong(1, accountNumber);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        history.add(new Transaction(
                                rs.getInt("transaction_id"),
                                rs.getLong("account_number"),
                                rs.getString("transaction_type"),
                                rs.getBigDecimal("amount"),
                                rs.getString("transaction_reference"),
                                rs.getTimestamp("transaction_date").toLocalDateTime()));
                    }
                }
            }
            return history;
        }
    }
//This method retrieve the transaction history for a specified account, with an optional filter for transaction type
    @Override
    public List<Transaction> getTransactionHistory(long accountNumber, String typeFilter)
            throws InvalidAccountException, SQLException {
        List<Transaction> all = getTransactionHistory(accountNumber);
        if (typeFilter == null || typeFilter.trim().isEmpty()) {
            return all;
        }
        final String prefix = typeFilter.trim().toUpperCase();
        return all.stream()
                .filter(t -> t.getType().startsWith(prefix))
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, BigDecimal> summarizeByType(List<Transaction> transactions) {
        Map<String, BigDecimal> totals = new TreeMap<>();
        for (Transaction t : transactions) {
            BigDecimal total = totals.getOrDefault(t.getType(), BigDecimal.ZERO);
            totals.put(t.getType(), total.add(t.getAmount()));
        }
        return totals;
    }
//This method calculates the net change in balance based on a list of transactions, 
    // treating credits as positive and debits as negative
    @Override
    public BigDecimal netChange(List<Transaction> transactions) {
        return transactions.stream()
                .map(t -> t.isCredit() ? t.getAmount() : t.getAmount().negate())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

//This private method retrieves an account's details from the database based on the account number, 
    //with an option to lock the row for update
    private Account getAccount(Connection con, long accountNumber, boolean lock)
            throws InvalidAccountException, SQLException {
        String sql = ACCOUNT_COLUMNS + "WHERE account_number = ?" + (lock ? " FOR UPDATE" : "");
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new InvalidAccountException(accountNumber);
                }
                return mapAccount(rs);
            }
        }
    }
//This private method takes a ResultSet and extracts the account information to create an Account object
    private Account mapAccount(ResultSet rs) throws SQLException {
        return buildAccount(rs.getLong("account_number"), rs.getInt("customer_id"),
                rs.getString("account_type"), rs.getBigDecimal("balance"),
                rs.getDate("created_date").toLocalDate());
    }
//Builds an Account object based on the account type, either CurrentAccount or SavingsAccount
    private Account buildAccount(long number, int customerId, String type, BigDecimal balance, LocalDate created) {
        if (CurrentAccount.TYPE.equalsIgnoreCase(type)) {
            return new CurrentAccount(number, customerId, balance, created);
        }
        return new SavingsAccount(number, customerId, balance, created);
    }
//Normalizes the account type input to ensure it matches either "Savings" or "Current", and throws an exception for invalid types
    private String normalizeAccountType(String type) {
        if (type != null) {
            if (SavingsAccount.TYPE.equalsIgnoreCase(type.trim())) {
                return SavingsAccount.TYPE;
            }
            if (CurrentAccount.TYPE.equalsIgnoreCase(type.trim())) {
                return CurrentAccount.TYPE;
            }
        }
        throw new IllegalArgumentException("Account type must be Savings or Current.");
    }
//Big decimal method validates the amount for deposit, withdrawal, or transfer operations
    private BigDecimal validateAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        if (amount.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("Amount can have at most two decimal places.");
        }
        BigDecimal scaled = amount.setScale(2);
        checkWithinLimit(scaled);
        return scaled;
    }
//checks if the new balance exceeds the maximum allowed balance and throws an exception if it does
    private void checkWithinLimit(BigDecimal value) {
        if (value.compareTo(MAX_BALANCE) > 0) {
            throw new IllegalArgumentException("Amount exceeds the maximum supported balance of "
                    + MAX_BALANCE.toPlainString() + ".");
        }
    }
//It updates the balance of a specified account in the database
    private void updateBalance(Connection con, long accountNumber, BigDecimal newBalance) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("UPDATE accounts SET balance = ? WHERE account_number = ?")) {
            ps.setBigDecimal(1, newBalance);
            ps.setLong(2, accountNumber);
            ps.executeUpdate();
        }
    }
//Method inserts a new transaction record into the transactions table in the database.
    private void insertTransaction(Connection con, long accountNumber, String type, BigDecimal amount,
                                   String reference, LocalDateTime when) throws SQLException {
        String sql = "INSERT INTO transactions (account_number, transaction_type, amount, "
                + "transaction_reference, transaction_date) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, accountNumber);
            ps.setString(2, type);
            ps.setBigDecimal(3, amount);
            ps.setString(4, reference);
            ps.setTimestamp(5, Timestamp.valueOf(when));
            ps.executeUpdate();
        }
    }
//boolean method checks if a customer with the given email exists in the database
    private boolean emailExists(Connection con, String email) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT 1 FROM customers WHERE email = ?")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
//boolean method checks if a customer with the given customer ID exists in the database
    private boolean customerExists(Connection con, int customerId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT 1 FROM customers WHERE customer_id = ?")) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
    // Checks whether the customer already has this account type.
    private boolean accountTypeExists(Connection con, int customerId, String type) throws SQLException {
        String sql = "SELECT 1 FROM accounts WHERE customer_id = ? AND account_type = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ps.setString(2, type);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
//Method generates a unique reference string for transactions, ensuring that each transaction can be uniquely identified.
    private String newReference() {
        return "TXN" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
    }

    private void rollbackQuietly(Connection con) {
        try {
            con.rollback();
        } catch (SQLException ignored) {

        }
    }
}
