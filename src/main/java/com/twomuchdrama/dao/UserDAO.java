package com.twomuchdrama.dao;

import com.twomuchdrama.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

public class UserDAO extends BaseDAO {
    public User create(User user) {
        String sql = "INSERT INTO users (full_name, username, email, password_hash) VALUES (?, ?, ?, ?)";
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, user.getFullName(), user.getUsername(), user.getEmail(), user.getPasswordHash());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) user.setId(keys.getInt(1));
            }
            return user;
        } catch (SQLException e) {
            throw error("Could not create the account", e);
        }
    }

    public Optional<User> findByUsernameOrEmail(String identifier) {
        String sql = "SELECT * FROM users WHERE LOWER(username) = LOWER(?) OR LOWER(email) = LOWER(?)";
        return querySingle(sql, identifier.trim(), identifier.trim());
    }

    public Optional<User> findById(int id) {
        return querySingle("SELECT * FROM users WHERE user_id = ?", id);
    }

    public boolean usernameExists(String username, int excludeUserId) {
        return exists("SELECT 1 FROM users WHERE LOWER(username) = LOWER(?) AND user_id <> ?", username.trim(), excludeUserId);
    }

    public boolean emailExists(String email, int excludeUserId) {
        return exists("SELECT 1 FROM users WHERE LOWER(email) = LOWER(?) AND user_id <> ?", email.trim(), excludeUserId);
    }

    public void updateProfile(User user) {
        executeUpdate("UPDATE users SET full_name = ?, username = ?, email = ? WHERE user_id = ?",
                user.getFullName(), user.getUsername(), user.getEmail(), user.getId());
    }

    public void updatePassword(int userId, String passwordHash) {
        executeUpdate("UPDATE users SET password_hash = ? WHERE user_id = ?", passwordHash, userId);
    }

    private Optional<User> querySingle(String sql, Object... params) {
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw error("Could not load user", e);
        }
    }

    private boolean exists(String sql, Object... params) {
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw error("Could not check user", e);
        }
    }

    private static User map(ResultSet rs) throws SQLException {
        return new User(rs.getInt("user_id"), rs.getString("full_name"), rs.getString("username"),
                rs.getString("email"), rs.getString("password_hash"), toLocalDateTime(rs.getTimestamp("created_at")));
    }
}
