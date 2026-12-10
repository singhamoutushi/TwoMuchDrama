package com.twomuchdrama.database;

import com.twomuchdrama.exception.DataAccessException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConnection {
    private static DatabaseConfig config;

    private DatabaseConnection() {
    }

    public static synchronized DatabaseConfig getConfig() {
        if (config == null) {
            config = DatabaseConfig.load();
        }
        return config;
    }

    public static Connection getConnection() throws SQLException {
        DatabaseConfig c = getConfig();
        return DriverManager.getConnection(c.getJdbcUrl(), c.getUser(), c.getPassword());
    }

    public static void testConnection() {
        try (Connection conn = getConnection()) {
            if (!conn.isValid(3)) {
                throw new DataAccessException("The MySQL connection is not valid.");
            }
        } catch (SQLException e) {
            DatabaseConfig c = getConfig();
            throw new DataAccessException(
                    "Could not connect to MySQL at " + c.getHost() + ":" + c.getPort()
                            + " as user '" + c.getUser() + "'.\n\n"
                            + "Reason: " + e.getMessage() + "\n\n"
                            + "Check that the MySQL server is running and that the user name and\n"
                            + "password in db.properties are correct.\n"
                            + "Settings loaded from: " + c.getSource(), e);
        }
    }
}
