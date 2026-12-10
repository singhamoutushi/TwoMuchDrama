package com.twomuchdrama.catalog;

import com.twomuchdrama.exception.DataAccessException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public final class BuiltInCatalog {
    public static final String RESOURCE = "/catalog/korean_titles.tsv";
    private static final String STATE_KEY = "BUILTIN";

    public record Entry(String type, String title, String koreanTitle, int year, String genre,
                        Integer length, String posterUrl) {
    }

    private BuiltInCatalog() {
    }

    public static List<Entry> entries() {
        String text;
        try (InputStream in = BuiltInCatalog.class.getResourceAsStream(RESOURCE)) {
            if (in == null) throw new DataAccessException("Missing catalogue resource " + RESOURCE);
            text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DataAccessException("Could not read catalogue resource " + RESOURCE, e);
        }
        List<Entry> list = new ArrayList<>();
        String[] lines = text.split("\\R");
        for (int i = 1; i < lines.length; i++) {
            if (lines[i].isBlank()) continue;
            String[] f = lines[i].split("\t", -1);
            if (f.length < 7) continue;
            Integer length = f[5].isBlank() ? null : Integer.valueOf(f[5].trim());
            list.add(new Entry(f[0].trim(), f[1].trim(), blankToNull(f[2]), Integer.parseInt(f[3].trim()),
                    f[4].trim(), length, blankToNull(f[6])));
        }
        return list;
    }

    public static void install(Connection conn) throws SQLException {
        List<Entry> entries = entries();
        int version = entries.hashCode();
        if (installedVersion(conn) == version) return;

        String find = "SELECT title_id FROM titles WHERE created_by IS NULL AND content_type = ? "
                + "AND (LOWER(title) = LOWER(?) OR LOWER(english_title) = LOWER(?)) AND ABS(release_year - ?) <= 1 LIMIT 1";
        String update = "UPDATE titles SET "
                + "poster_url = IF(poster_url IS NULL OR poster_url = '', ?, poster_url), "
                + "korean_title = IF(korean_title IS NULL OR korean_title = '', ?, korean_title), "
                + "total_episodes = IF(content_type = 'DRAMA' AND total_episodes IS NULL, ?, total_episodes), "
                + "runtime = IF(content_type = 'MOVIE' AND runtime IS NULL, ?, runtime) WHERE title_id = ?";
        String insert = "INSERT INTO titles (title, korean_title, english_title, content_type, genre, release_year, "
                + "description, total_episodes, runtime, poster_url, source, external_id, popularity, genres, details_loaded) "
                + "VALUES (?, ?, ?, ?, ?, ?, NULL, ?, ?, ?, 'LOCAL', NULL, ?, ?, 1)";

        boolean auto = conn.getAutoCommit();
        conn.setAutoCommit(false);
        try (PreparedStatement fs = conn.prepareStatement(find);
             PreparedStatement us = conn.prepareStatement(update);
             PreparedStatement is = conn.prepareStatement(insert)) {
            for (Entry e : entries) {
                boolean drama = "DRAMA".equals(e.type());
                fs.setString(1, e.type());
                fs.setString(2, e.title());
                fs.setString(3, e.title());
                fs.setInt(4, e.year());
                Integer existing = null;
                try (ResultSet rs = fs.executeQuery()) {
                    if (rs.next()) existing = rs.getInt(1);
                }
                if (existing != null) {
                    us.setString(1, e.posterUrl());
                    us.setString(2, e.koreanTitle());
                    setInt(us, 3, drama ? e.length() : null);
                    setInt(us, 4, drama ? null : e.length());
                    us.setInt(5, existing);
                    us.addBatch();
                } else {
                    is.setString(1, e.title());
                    is.setString(2, e.koreanTitle());
                    is.setString(3, e.title());
                    is.setString(4, e.type());
                    is.setString(5, e.genre());
                    is.setInt(6, e.year());
                    setInt(is, 7, drama ? e.length() : null);
                    setInt(is, 8, drama ? null : e.length());
                    is.setString(9, e.posterUrl());
                    is.setInt(10, Math.max(1, e.year() - 1990));
                    is.setString(11, e.genre());
                    is.addBatch();
                }
            }
            us.executeBatch();
            is.executeBatch();
            try (PreparedStatement st = conn.prepareStatement(
                    "INSERT INTO sync_state (source, last_page, item_count, completed, last_run, message) "
                            + "VALUES (?, ?, ?, 1, NOW(), ?) ON DUPLICATE KEY UPDATE last_page = VALUES(last_page), "
                            + "item_count = VALUES(item_count), completed = 1, last_run = NOW(), message = VALUES(message)")) {
                st.setString(1, STATE_KEY);
                st.setInt(2, version);
                st.setInt(3, entries.size());
                st.setString(4, "Built-in K-Drama and K-Movie catalogue 2000-2026");
                st.executeUpdate();
            }
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(auto);
        }
    }

    private static int installedVersion(Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT last_page FROM sync_state WHERE source = ?")) {
            ps.setString(1, STATE_KEY);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private static void setInt(PreparedStatement ps, int index, Integer value) throws SQLException {
        if (value == null) ps.setNull(index, Types.INTEGER);
        else ps.setInt(index, value);
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
