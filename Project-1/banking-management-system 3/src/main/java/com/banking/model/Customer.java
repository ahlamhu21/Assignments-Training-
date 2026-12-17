package com.banking.model;

import java.util.ArrayList;
import java.util.List;

public class Customer {
//private to ensure encapsulation and data hiding
    private int customerId;
    private String customerName;
    private String email;
    private String phone;
    private final List<Account> accounts = new ArrayList<>();

    public Customer() {
    }
//constructors for customer necessary details
    public Customer(String customerName, String email, String phone) {
        this.customerName = customerName;
        this.email = email;
        this.phone = phone;
    }

    public Customer(int customerId, String customerName, String email, String phone) {
        this(customerName, email, phone);
        this.customerId = customerId;
    }
//Setters and getters for the private fields to allow controlled access
    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public List<Account> getAccounts() { return accounts; }
    public void addAccount(Account account) { accounts.add(account); }

    @Override
    public String toString() {
        return "Customer #" + customerId + " | " + customerName + " | " + email + " | " + phone;
    }
}
