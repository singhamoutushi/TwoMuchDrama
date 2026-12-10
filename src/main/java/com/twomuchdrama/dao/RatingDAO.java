package com.twomuchdrama.dao;

import com.twomuchdrama.model.Rating;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class RatingDAO extends BaseDAO {
    public void save(int userId, int titleId, Rating rating) {
        executeUpdate("INSERT INTO ratings (user_id, title_id, rating) VALUES (?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE rating = VALUES(rating)", userId, titleId, rating.getValue());
    }

    public void delete(int userId, int titleId) {
        executeUpdate("DELETE FROM ratings WHERE user_id = ? AND title_id = ?", userId, titleId);
    }

    public Optional<Rating> find(int userId, int titleId) {
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM ratings WHERE user_id = ? AND title_id = ?")) {
            bind(ps, userId, titleId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return Optional.empty();
                return Optional.of(new Rating(rs.getInt("rating_id"), userId, titleId, rs.getInt("rating")));
            }
        } catch (SQLException e) {
            throw error("Could not load rating", e);
        }
    }
}
