package com.twomuchdrama.dao;

import com.twomuchdrama.model.Drama;
import com.twomuchdrama.model.UserStatistics;
import com.twomuchdrama.model.WatchStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class StatisticsDAO extends BaseDAO {
    public UserStatistics load(int userId) {
        UserStatistics s = new UserStatistics();
        try (Connection conn = connect()) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT status, COUNT(*) FROM watchlist WHERE user_id = ? GROUP BY status")) {
                bind(ps, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) s.setStatusCount(WatchStatus.fromDatabase(rs.getString(1)), rs.getInt(2));
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COUNT(*), "
                            + " SUM(t.content_type = 'DRAMA'), SUM(t.content_type = 'MOVIE'), "
                            + " SUM(t.content_type = 'DRAMA' AND w.status = 'COMPLETED'), "
                            + " SUM(t.content_type = 'MOVIE' AND w.status = 'COMPLETED'), "
                            + " COALESCE(SUM(CASE WHEN t.content_type = 'DRAMA' THEN LEAST(COALESCE(p.watched_episodes,0), t.total_episodes) ELSE 0 END),0), "
                            + " COALESCE(SUM(CASE WHEN t.content_type = 'MOVIE' AND w.status = 'COMPLETED' THEN t.runtime ELSE 0 END),0) "
                            + "FROM watchlist w JOIN titles t ON t.title_id = w.title_id "
                            + "LEFT JOIN episode_progress p ON p.user_id = w.user_id AND p.title_id = w.title_id "
                            + "WHERE w.user_id = ?")) {
                bind(ps, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        s.setTotalTracked(rs.getInt(1));
                        s.setTotalDramas(rs.getInt(2));
                        s.setTotalMovies(rs.getInt(3));
                        s.setDramasCompleted(rs.getInt(4));
                        s.setMoviesWatched(rs.getInt(5));
                        s.setEpisodesWatched(rs.getInt(6));
                        s.setEstimatedMinutesWatched(rs.getInt(6) * Drama.AVERAGE_EPISODE_MINUTES + rs.getInt(7));
                    }
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT AVG(r.rating), COUNT(*) FROM ratings r "
                            + "JOIN watchlist w ON w.user_id = r.user_id AND w.title_id = r.title_id WHERE r.user_id = ?")) {
                bind(ps, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        s.setAverageRating(rs.getDouble(1));
                        s.setRatedCount(rs.getInt(2));
                    }
                }
            }

            s.setReviewCount(count(conn, "SELECT COUNT(*) FROM reviews WHERE user_id = ?", userId));
            s.setFavoriteCount(count(conn, "SELECT COUNT(*) FROM favorites WHERE user_id = ?", userId));

            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT t.genre, COUNT(*) AS c, AVG(r.rating) AS avg_r FROM watchlist w "
                            + "JOIN titles t ON t.title_id = w.title_id "
                            + "LEFT JOIN ratings r ON r.user_id = w.user_id AND r.title_id = w.title_id "
                            + "WHERE w.user_id = ? GROUP BY t.genre ORDER BY c DESC, avg_r DESC, t.genre")) {
                bind(ps, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        if (s.getFavoriteGenre() == null) s.setFavoriteGenre(rs.getString(1));
                        s.getGenreCounts().put(rs.getString(1), rs.getInt(2));
                    }
                }
            }

            String topSql = "SELECT t.title, r.rating FROM ratings r "
                    + "JOIN titles t ON t.title_id = r.title_id "
                    + "JOIN watchlist w ON w.user_id = r.user_id AND w.title_id = r.title_id "
                    + "WHERE r.user_id = ? AND t.content_type = ? ORDER BY r.rating DESC, t.title LIMIT 1";
            try (PreparedStatement ps = conn.prepareStatement(topSql)) {
                bind(ps, userId, "DRAMA");
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        s.setHighestRatedDrama(rs.getString(1));
                        s.setHighestRatedDramaScore(rs.getInt(2));
                    }
                }
                bind(ps, userId, "MOVIE");
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        s.setHighestRatedMovie(rs.getString(1));
                        s.setHighestRatedMovieScore(rs.getInt(2));
                    }
                }
            }
        } catch (SQLException e) {
            throw error("Could not calculate statistics", e);
        }
        return s;
    }

    private static int count(Connection conn, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }
}
