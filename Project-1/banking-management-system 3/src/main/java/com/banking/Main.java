package com.banking;

import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.model.Account;
import com.banking.model.Customer;
import com.banking.model.Transaction;
import com.banking.operations.BankingOperations;
import com.banking.utility.InputUtility;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

public class Main {
//Here in the main class we are creating a static instance of the BankOperations interface
	// This instance will be used to perform various banking operations throughout the application.
    private static final BankOperations BANK = new BankingOperations();
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void main(String[] args) {
        try {
            boolean running = true;
            while (running) {
                printMenu();
                int choice = InputUtility.readInt("Enter your choice: ");
                System.out.println();
                try {
                switch (choice) {
                    case 1: createCustomer(); break;
                    case 2: createAccount(); break;
                    case 3: viewCustomer(); break;
                    case 4: deposit(); break;
                    case 5: withdraw(); break;
                    case 6: checkBalance(); break;
                    case 7: transfer(); break;
                    case 8: viewHistory(); break;
                    case 9:
                        System.out.println("Thank you for using the Banking Management System. Goodbye!");
                        running = false;
                        break;
                    default:
                        System.out.println("Invalid choice. Please enter a number from 1 to 9.");
                }
                } catch (InvalidAccountException | InsufficientBalanceException | IllegalArgumentException e) {
                    System.out.println("Error: " + e.getMessage());
                } catch (SQLException e) {
                    System.out.println("Database error: " + e.getMessage());
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println();
            System.out.println("Input closed. Exiting.");
        }
    }
//prints the menu options for the banking management system to the console
    private static void printMenu() {
        System.out.println();
        System.out.println("====================================");
        System.out.println("       BANKING MANAGEMENT SYSTEM");
        System.out.println("====================================");
        System.out.println();
        System.out.println("1. Create Customer");
        System.out.println("2. Create Bank Account");
        System.out.println("3. View Customer Details");
        System.out.println("4. Deposit Money");
        System.out.println("5. Withdraw Money");
        System.out.println("6. Check Account Balance");
        System.out.println("7. Transfer Money");
        System.out.println("8. View Transaction History");
        System.out.println("9. Exit");
        System.out.println();
    }



//This Method handles ..when creating a new customer. 
//It prompts the user for the customer's name, email, and phone number, then calls the BANK.createCustomer method to create the customer in the database. 
// Then, it prints a success message with the new customer's ID
    private static void createCustomer() throws SQLException {
        String name = InputUtility.readString("Customer name : ");
        String email = InputUtility.readString("Email         : ");
        String phone = InputUtility.readString("Phone         : ");
        Customer customer = BANK.createCustomer(name, email, phone);
        System.out.println("Customer created successfully. Customer ID: " + customer.getCustomerId());
    }
//Creates a new bank account for an existing customer. 
//It will give the user the option to choose between a Savings or Current account type.
    private static void createAccount() throws SQLException {
        int customerId = InputUtility.readInt("Customer ID : ");
        System.out.println("Account type:  1. Savings   2. Current");
        int typeChoice = InputUtility.readIntInRange("Select type (1-2) : ", 1, 2);
        String type = typeChoice == 1 ? "Savings" : "Current";
        Account account = BANK.createAccount(customerId, type);
        System.out.println(type + " account created. Account number: " + account.getAccountNumber()
                + " (opening balance 0.00)");
    }
//views the details of a customer, including their accounts.
    private static void viewCustomer() throws SQLException {
        int customerId = InputUtility.readInt("Customer ID : ");
        Customer customer = BANK.getCustomer(customerId);
        System.out.println("Customer ID : " + customer.getCustomerId());
        System.out.println("Name        : " + customer.getCustomerName());
        System.out.println("Email       : " + customer.getEmail());
        System.out.println("Phone       : " + customer.getPhone());
        if (customer.getAccounts().isEmpty()) {
            System.out.println("Accounts    : none");
        } else {
            System.out.println("Accounts    :");
            for (Account a : customer.getAccounts()) {
                System.out.println("  - " + a);
            }
        }
    }
//Deposits money into a specified account. 
 //Asks for the account number and deposit amount, then calls the BANK.deposit method.
    private static void deposit() throws InvalidAccountException, SQLException {
        long accountNumber = InputUtility.readLong("Account number : ");
        BigDecimal amount = InputUtility.readAmount("Deposit amount : ");
        String reference = BANK.deposit(accountNumber, amount);
        System.out.println("Deposit successful. Reference: " + reference);
        System.out.println("New balance: " + BANK.getBalance(accountNumber).toPlainString());
    }
//Withdraws money from a specified account.
    private static void withdraw() throws InvalidAccountException, InsufficientBalanceException, SQLException {
        long accountNumber = InputUtility.readLong("Account number    : ");
        BigDecimal amount = InputUtility.readAmount("Withdrawal amount : ");
        String reference = BANK.withdraw(accountNumber, amount);
        System.out.println("Withdrawal successful. Reference: " + reference);
        System.out.println("New balance: " + BANK.getBalance(accountNumber).toPlainString());
    }
//Checks the balance of a specified account
    private static void checkBalance() throws InvalidAccountException, SQLException {
        long accountNumber = InputUtility.readLong("Account number : ");
        Account account = BANK.getAccount(accountNumber);
        System.out.println(account.getDescription());
        System.out.println("Current balance: " + account.getBalance().toPlainString());
    }
//Transfers money from one account to another
    private static void transfer() throws InvalidAccountException, InsufficientBalanceException, SQLException {
        long from = InputUtility.readLong("Sender account number   : ");
        long to = InputUtility.readLong("Receiver account number : ");
        BigDecimal amount = InputUtility.readAmount("Transfer amount          : ");
        String reference = BANK.transfer(from, to, amount);
        System.out.println("Transfer successful. Reference: " + reference);
        System.out.println("Sender balance: " + BANK.getBalance(from).toPlainString());
    }
//Views the transaction history for a specified account
    private static void viewHistory() throws InvalidAccountException, SQLException {
        long accountNumber = InputUtility.readLong("Account number : ");
        System.out.println("Filter:  1. All   2. Deposits   3. Withdrawals   4. Transfers");
        int filterChoice = InputUtility.readIntInRange("Select filter (1-4) : ", 1, 4);
        String[] filters = {"", "DEPOSIT", "WITHDRAWAL", "TRANSFER"};
//Retrieves the transaction history based on the selected filter and displays it in a formatted way 
        List<Transaction> history = BANK.getTransactionHistory(accountNumber, filters[filterChoice - 1]);
        if (history.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }

        System.out.println();
        System.out.printf("%-20s %-16s %15s  %s%n", "Date", "Type", "Amount", "Reference");
        System.out.println("---------------------------------------------------------------------");
        for (Transaction t : history) {
            System.out.printf("%-20s %-16s %15s  %s%n",
                    t.getDate().format(DATE_FORMAT), t.getType(), t.getAmount().toPlainString(), t.getReference());
        }
//Displays a summary of the transactions, including the total amounts for each transaction type and the net change in the account balance.
        System.out.println();
        System.out.println("Summary (" + history.size() + " transactions)");
        for (Map.Entry<String, BigDecimal> e : BANK.summarizeByType(history).entrySet()) {
            System.out.printf("  %-16s %15s%n", e.getKey(), e.getValue().toPlainString());
        }
        System.out.println("  Net change       " + String.format("%15s", BANK.netChange(history).toPlainString()));
    }
}
