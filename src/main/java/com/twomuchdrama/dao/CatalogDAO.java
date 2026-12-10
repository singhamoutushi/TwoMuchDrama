package com.twomuchdrama.dao;

import com.twomuchdrama.catalog.CatalogItem;
import com.twomuchdrama.catalog.TitleDetails;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.List;

public class CatalogDAO extends BaseDAO {
    public record SyncState(String source, int lastPage, int itemCount, boolean completed,
                            LocalDateTime lastRun, String message) {
    }

    private static final String MATCH_SAMPLE =
            "UPDATE titles SET source = ?, external_id = ?, poster_url = IF((poster_url IS NULL OR poster_url LIKE 'https://api.tvmaze.com/search/%' OR poster_url LIKE 'https://en.wikipedia.org/w/api.php%'), COALESCE(?, poster_url), poster_url), popularity = ?, "
                    + "genres = COALESCE(genres, ?), details_loaded = IF(description IS NULL OR description = '', 0, 1) "
                    + "WHERE created_by IS NULL AND source = 'LOCAL' AND content_type = ? "
                    + "AND (LOWER(title) = LOWER(?) OR LOWER(english_title) = LOWER(?)) "
                    + "AND ABS(release_year - ?) <= 1 LIMIT 1";

    private static final String UPSERT =
            "INSERT INTO titles (title, korean_title, english_title, content_type, genre, release_year, description, "
                    + "total_episodes, runtime, poster_url, source, external_id, popularity, genres, details_loaded) "
                    + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?) "
                    + "ON DUPLICATE KEY UPDATE title = VALUES(title), english_title = VALUES(english_title), "
                    + "genre = VALUES(genre), release_year = VALUES(release_year), "
                    + "poster_url = COALESCE(VALUES(poster_url), poster_url), popularity = VALUES(popularity), "
                    + "genres = VALUES(genres), "
                    + "description = IF(VALUES(description) IS NULL OR VALUES(description) = '', description, VALUES(description))";

    public int saveItems(List<CatalogItem> items) {
        if (items.isEmpty()) return 0;
        try (Connection conn = connect()) {
            conn.setAutoCommit(false);
            try (PreparedStatement match = conn.prepareStatement(MATCH_SAMPLE);
                 PreparedStatement upsert = conn.prepareStatement(UPSERT)) {
                for (CatalogItem it : items) {
                    bind(match, it.source(), it.externalId(), it.posterUrl(), it.popularity(), it.genres(),
                            it.type().name(), it.title(), it.title(), it.year());
                    if (match.executeUpdate() > 0) continue;

                    upsert.setString(1, it.title());
                    upsert.setString(2, it.koreanTitle());
                    upsert.setString(3, it.title());
                    upsert.setString(4, it.type().name());
                    upsert.setString(5, it.genre());
                    upsert.setInt(6, it.year());
                    upsert.setString(7, it.description());
                    setNullableInt(upsert, 8, it.episodes());
                    setNullableInt(upsert, 9, it.runtime());
                    upsert.setString(10, it.posterUrl());
                    upsert.setString(11, it.source());
                    upsert.setString(12, it.externalId());
                    upsert.setInt(13, it.popularity());
                    upsert.setString(14, it.genres());
                    upsert.setBoolean(15, it.detailsLoaded());
                    upsert.addBatch();
                }
                upsert.executeBatch();
                conn.commit();
                return items.size();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw error("Could not save catalogue titles", e);
        }
    }

    public void saveDetails(int titleId, TitleDetails d) {
        String sql = "UPDATE titles SET "
                + "total_episodes = CASE WHEN content_type = 'DRAMA' THEN COALESCE(?, total_episodes) ELSE total_episodes END, "
                + "runtime = CASE WHEN content_type = 'MOVIE' THEN COALESCE(?, runtime) ELSE runtime END, "
                + "korean_title = IF(korean_title IS NULL OR korean_title = '', ?, korean_title), "
                + "description = IF(description IS NULL OR description = '', ?, description), "
                + "poster_url = IF((poster_url IS NULL OR poster_url LIKE 'https://api.tvmaze.com/search/%' OR poster_url LIKE 'https://en.wikipedia.org/w/api.php%'), COALESCE(?, poster_url), poster_url), details_loaded = 1 WHERE title_id = ?";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            setNullableInt(ps, 1, d.episodes());
            setNullableInt(ps, 2, d.runtime());
            ps.setString(3, d.koreanTitle());
            ps.setString(4, d.description());
            ps.setString(5, d.posterUrl());
            ps.setInt(6, titleId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw error("Could not save title details", e);
        }
    }

    public SyncState loadState(String source) {
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM sync_state WHERE source = ?")) {
            bind(ps, source);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return new SyncState(source, 0, 0, false, null, null);
                Timestamp t = rs.getTimestamp("last_run");
                return new SyncState(source, rs.getInt("last_page"), rs.getInt("item_count"),
                        rs.getBoolean("completed"), t == null ? null : t.toLocalDateTime(), rs.getString("message"));
            }
        } catch (SQLException e) {
            throw error("Could not read sync state", e);
        }
    }

    public void saveState(String source, int lastPage, boolean completed, String message) {
        executeUpdate("INSERT INTO sync_state (source, last_page, item_count, completed, last_run, message) "
                        + "VALUES (?, ?, (SELECT COUNT(*) FROM titles WHERE source = ?), ?, NOW(), ?) "
                        + "ON DUPLICATE KEY UPDATE last_page = VALUES(last_page), item_count = VALUES(item_count), "
                        + "completed = VALUES(completed), last_run = NOW(), message = VALUES(message)",
                source, lastPage, source, completed, message == null ? null : message.substring(0, Math.min(250, message.length())));
    }

    private static void setNullableInt(PreparedStatement ps, int index, Integer value) throws SQLException {
        if (value == null) ps.setNull(index, Types.INTEGER);
        else ps.setInt(index, value);
    }
}
