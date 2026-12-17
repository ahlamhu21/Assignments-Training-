package com.banking;

import com.banking.model.*;
import com.banking.exception.InsufficientBalanceException;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class AccountTest {
    @Test
    void testPolymorphism() {
        Account account = new SavingsAccount(1, 1, BigDecimal.TEN, LocalDate.now());
        assertEquals("Savings account (no overdraft)", account.getDescription());
        account = new CurrentAccount(2, 1, BigDecimal.TEN, LocalDate.now());
        assertEquals("Current account (no overdraft)", account.getDescription());
    }

    @Test
    void testValidWithdrawal() {
        Account account = new SavingsAccount(1, 1, BigDecimal.TEN, LocalDate.now());
        assertDoesNotThrow(() -> account.validateWithdrawal(BigDecimal.TEN));
    }

    @Test
    void testInsufficientBalance() {
        Account account = new SavingsAccount(1, 1, BigDecimal.TEN, LocalDate.now());
        assertThrows(InsufficientBalanceException.class,
                () -> account.validateWithdrawal(new BigDecimal("20")));
    }
}
