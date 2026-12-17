package com.banking;

import com.banking.database.DBConnection;
import com.banking.operations.BankingOperations;
import com.banking.model.Account;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.sql.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BankingOperationsTest {
    private DBConnection database;
    private BankingOperations bank;

    @BeforeEach
    void setup() {
        database = mock(DBConnection.class);
        bank = new BankingOperations(database);
    }

    @Test
    void testGetBalance() throws Exception {
        // Arrange: fake the database response.
        Connection connection = mock(Connection.class);
        PreparedStatement statement = mock(PreparedStatement.class);
        ResultSet result = mock(ResultSet.class);
        when(database.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenReturn(statement);
        when(statement.executeQuery()).thenReturn(result);
        when(result.next()).thenReturn(true);
        when(result.getLong("account_number")).thenReturn(1L);
        when(result.getString("account_type")).thenReturn("Savings");
        when(result.getBigDecimal("balance")).thenReturn(new BigDecimal("100.00"));
        when(result.getDate("created_date")).thenReturn(Date.valueOf("2026-01-01"));

        // Act and assert.
        assertEquals(new BigDecimal("100.00"), bank.getBalance(1));
        verify(statement).setLong(1, 1L);
    }

    @Test
    void testInvalidDeposit() {
        assertThrows(IllegalArgumentException.class,
                () -> bank.deposit(1, BigDecimal.ZERO));
        verifyNoInteractions(database);
    }

    @Test
    void testDuplicateSavingsAccount() throws Exception {
        assertDuplicateAccountRejected(" savings ", "Savings");
    }

    @Test
    void testDuplicateCurrentAccount() throws Exception {
        assertDuplicateAccountRejected("Current", "Current");
    }

    private void assertDuplicateAccountRejected(String input, String type) throws Exception {
        Connection connection = mock(Connection.class);
        PreparedStatement customerCheck = mock(PreparedStatement.class);
        PreparedStatement accountCheck = mock(PreparedStatement.class);
        ResultSet customerResult = mock(ResultSet.class);
        ResultSet accountResult = mock(ResultSet.class);

        when(database.getConnection()).thenReturn(connection);
        when(connection.prepareStatement("SELECT 1 FROM customers WHERE customer_id = ?"))
                .thenReturn(customerCheck);
        when(customerCheck.executeQuery()).thenReturn(customerResult);
        when(customerResult.next()).thenReturn(true);
        when(connection.prepareStatement("SELECT 1 FROM accounts WHERE customer_id = ? AND account_type = ?"))
                .thenReturn(accountCheck);
        when(accountCheck.executeQuery()).thenReturn(accountResult);
        when(accountResult.next()).thenReturn(true);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> bank.createAccount(4, input));

        assertEquals("Customer 4 already has a " + type + " account.", error.getMessage());
        verify(accountCheck).setInt(1, 4);
        verify(accountCheck).setString(2, type);
        verify(connection, never()).prepareStatement("SELECT 1 FROM accounts WHERE account_number = ?");
        verify(connection, never()).prepareStatement(startsWith("INSERT INTO accounts"));
    }

    @Test
    void testCreateOneAccountOfEachType() throws Exception {
        Connection connection = mock(Connection.class);
        PreparedStatement customerCheck = mock(PreparedStatement.class);
        PreparedStatement accountCheck = mock(PreparedStatement.class);
        PreparedStatement numberCheck = mock(PreparedStatement.class);
        PreparedStatement insert = mock(PreparedStatement.class);
        ResultSet customerResult = mock(ResultSet.class);
        ResultSet accountResult = mock(ResultSet.class);
        ResultSet numberResult = mock(ResultSet.class);

        when(database.getConnection()).thenReturn(connection);
        when(connection.prepareStatement("SELECT 1 FROM customers WHERE customer_id = ?"))
                .thenReturn(customerCheck);
        when(customerCheck.executeQuery()).thenReturn(customerResult);
        when(customerResult.next()).thenReturn(true);
        when(connection.prepareStatement("SELECT 1 FROM accounts WHERE customer_id = ? AND account_type = ?"))
                .thenReturn(accountCheck);
        when(accountCheck.executeQuery()).thenReturn(accountResult);
        when(accountResult.next()).thenReturn(false);
        when(connection.prepareStatement("SELECT 1 FROM accounts WHERE account_number = ?"))
                .thenReturn(numberCheck);
        when(numberCheck.executeQuery()).thenReturn(numberResult);
        when(numberResult.next()).thenReturn(false);
        when(connection.prepareStatement(startsWith("INSERT INTO accounts"))).thenReturn(insert);
        when(insert.executeUpdate()).thenReturn(1);

        Account savings = bank.createAccount(4, "Savings");
        Account current = bank.createAccount(4, "Current");

        assertEquals(4, savings.getCustomerId());
        assertEquals(4, current.getCustomerId());
        assertEquals("Savings", savings.getAccountType());
        assertEquals("Current", current.getAccountType());
        assertEquals(new BigDecimal("0.00"), current.getBalance());
        verify(accountCheck).setString(2, "Savings");
        verify(accountCheck).setString(2, "Current");
        verify(insert, times(2)).executeUpdate();
    }
}
