package com.twomuchdrama.dao;

import com.twomuchdrama.database.DatabaseConnection;
import com.twomuchdrama.exception.DataAccessException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

public abstract class BaseDAO {
    protected Connection connect() throws SQLException {
        return DatabaseConnection.getConnection();
    }

    protected static void bind(PreparedStatement ps, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }

    protected int executeUpdate(String sql, Object... params) {
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, params);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw error("Database update failed", e);
        }
    }

    protected static DataAccessException error(String message, SQLException e) {
        return new DataAccessException(message + ": " + e.getMessage(), e);
    }

    protected static LocalDateTime toLocalDateTime(Timestamp ts) {
        return ts == null ? null : ts.toLocalDateTime();
    }
}
