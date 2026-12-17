package com.banking.database;

import java.io.InputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {
    // Read the MySQL settings from the db.properties file and establish a connection to the database
    public Connection getConnection() throws SQLException {
        Properties settings = new Properties();
        try (InputStream input = getClass().getResourceAsStream("/db.properties")) {
            if (input == null) {
                throw new SQLException("db.properties not found");
            }
            settings.load(input);
        } catch (IOException e) {
            throw new SQLException("Cannot read database settings", e);
        }
        String password = System.getenv("BANK_DB_PASSWORD");
        if (password == null) {
            password = settings.getProperty("db.password");
        }
        return DriverManager.getConnection(settings.getProperty("db.url"),
                settings.getProperty("db.user"), password);
    }
}
