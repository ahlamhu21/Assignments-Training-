package com.banking.utility;

import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class AccountNumberGenerator {
// This class generates unique account numbers for bank accounts. 
	//It uses a SecureRandom instance to generate random numbers and checks the database and MAX_ATTEMPTS to ensure uniqueness.
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int MAX_ATTEMPTS = 10;
//empty private constructor to prevent instantiation of the utility class
    private AccountNumberGenerator() {
    }
//Method to generate a unique account number by generating random numbers and checking the database for uniqueness.
    public static long generate(Connection con) throws SQLException {
        for (int i = 0; i < MAX_ATTEMPTS; i++) {
            long candidate = 1_000_000_000L + (long) (RANDOM.nextDouble() * 9_000_000_000L);
            if (!exists(con, candidate)) {
                return candidate;
            }
        }
        throw new SQLException("Could not generate a unique account number. Please try again.");
    }
//Method to check if a generated account number already exists in the database.
    private static boolean exists(Connection con, long accountNumber) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT 1 FROM accounts WHERE account_number = ?")) {
            ps.setLong(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
