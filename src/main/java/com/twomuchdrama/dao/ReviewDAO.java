package com.twomuchdrama.dao;

import com.twomuchdrama.model.Review;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class ReviewDAO extends BaseDAO {
    public void save(int userId, int titleId, Review review) {
        executeUpdate("INSERT INTO reviews (user_id, title_id, review_text, review_date) VALUES (?, ?, ?, NOW()) "
                + "ON DUPLICATE KEY UPDATE review_text = VALUES(review_text), review_date = NOW()",
                userId, titleId, review.getText());
    }

    public void delete(int userId, int titleId) {
        executeUpdate("DELETE FROM reviews WHERE user_id = ? AND title_id = ?", userId, titleId);
    }

    public Optional<Review> find(int userId, int titleId) {
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM reviews WHERE user_id = ? AND title_id = ?")) {
            bind(ps, userId, titleId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return Optional.empty();
                return Optional.of(new Review(rs.getInt("review_id"), userId, titleId,
                        rs.getString("review_text"), toLocalDateTime(rs.getTimestamp("review_date"))));
            }
        } catch (SQLException e) {
            throw error("Could not load review", e);
        }
    }
}
