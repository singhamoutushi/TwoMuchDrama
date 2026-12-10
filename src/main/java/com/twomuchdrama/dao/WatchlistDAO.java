package com.twomuchdrama.dao;

import com.twomuchdrama.model.Entertainment;
import com.twomuchdrama.model.Rating;
import com.twomuchdrama.model.Review;
import com.twomuchdrama.model.WatchStatus;
import com.twomuchdrama.model.Watchlist;
import com.twomuchdrama.model.WatchlistEntry;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class WatchlistDAO extends BaseDAO {
    private static final String LOAD_SQL =
            "SELECT t.*, w.watchlist_id, w.user_id, w.status, w.date_added, "
                    + "       p.watched_episodes, r.rating_id, r.rating, "
                    + "       rv.review_id, rv.review_text, rv.review_date, "
                    + "       (f.favorite_id IS NOT NULL) AS is_favorite "
                    + "FROM watchlist w "
                    + "JOIN titles t ON t.title_id = w.title_id "
                    + "LEFT JOIN episode_progress p ON p.user_id = w.user_id AND p.title_id = w.title_id "
                    + "LEFT JOIN ratings r          ON r.user_id = w.user_id AND r.title_id = w.title_id "
                    + "LEFT JOIN reviews rv         ON rv.user_id = w.user_id AND rv.title_id = w.title_id "
                    + "LEFT JOIN favorites f        ON f.user_id = w.user_id AND f.title_id = w.title_id "
                    + "WHERE w.user_id = ? ";

    public Watchlist loadWatchlist(int userId) {
        List<WatchlistEntry> entries = new ArrayList<>();
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(LOAD_SQL + "ORDER BY w.date_added DESC")) {
            bind(ps, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) entries.add(mapEntry(rs));
            }
        } catch (SQLException e) {
            throw error("Could not load the watchlist", e);
        }
        return new Watchlist(entries);
    }

    public boolean exists(int userId, int titleId) {
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM watchlist WHERE user_id = ? AND title_id = ?")) {
            bind(ps, userId, titleId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw error("Could not check the watchlist", e);
        }
    }

    public void add(int userId, int titleId, WatchStatus status) {
        executeUpdate("INSERT INTO watchlist (user_id, title_id, status) VALUES (?, ?, ?)", userId, titleId, status.name());
    }

    public void updateStatus(int userId, int titleId, WatchStatus status) {
        executeUpdate("UPDATE watchlist SET status = ? WHERE user_id = ? AND title_id = ?", status.name(), userId, titleId);
    }

    public void remove(int userId, int titleId) {
        String[] tables = {"episode_progress", "ratings", "reviews", "favorites", "watchlist"};
        try (Connection conn = connect()) {
            conn.setAutoCommit(false);
            try {
                for (String table : tables) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "DELETE FROM " + table + " WHERE user_id = ? AND title_id = ?")) {
                        bind(ps, userId, titleId);
                        ps.executeUpdate();
                    }
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw error("Could not remove the title", e);
        }
    }

    private static WatchlistEntry mapEntry(ResultSet rs) throws SQLException {
        Entertainment content = EntertainmentDAO.mapRow(rs);
        WatchlistEntry entry = new WatchlistEntry(rs.getInt("watchlist_id"), rs.getInt("user_id"), content,
                WatchStatus.fromDatabase(rs.getString("status")), toLocalDateTime(rs.getTimestamp("date_added")));
        entry.setWatchedEpisodes(rs.getInt("watched_episodes"));
        int ratingId = rs.getInt("rating_id");
        if (!rs.wasNull()) {
            entry.setRating(new Rating(ratingId, entry.getUserId(), content.getId(), rs.getInt("rating")));
        }
        int reviewId = rs.getInt("review_id");
        if (!rs.wasNull()) {
            entry.setReview(new Review(reviewId, entry.getUserId(), content.getId(),
                    rs.getString("review_text"), toLocalDateTime(rs.getTimestamp("review_date"))));
        }
        entry.setFavorite(rs.getBoolean("is_favorite"));
        return entry;
    }
}
