package com.twomuchdrama.database;

import com.twomuchdrama.catalog.BuiltInCatalog;
import com.twomuchdrama.exception.DataAccessException;
import com.twomuchdrama.util.PasswordUtil;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public final class DatabaseInitializer {
    public static final String DEMO_USERNAME = "demo";
    public static final String DEMO_PASSWORD = "demo123";

    private DatabaseInitializer() {
    }

    public static void initialize() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            runScript(conn, "/sql/schema.sql");
            upgradeSchema(conn);
            if (count(conn, "SELECT COUNT(*) FROM titles WHERE created_by IS NULL") == 0) {
                runScript(conn, "/sql/seed_titles.sql");
            }
            BuiltInCatalog.install(conn);
            if (count(conn, "SELECT COUNT(*) FROM users") == 0) {
                seedDemoAccount(conn);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not initialise the database: " + e.getMessage(), e);
        }
    }

    private static void upgradeSchema(Connection conn) throws SQLException {
        String check = "SELECT COUNT(*) FROM information_schema.COLUMNS "
                + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'titles' AND COLUMN_NAME = 'poster_url'";
        if (count(conn, check) > 0) return;
        String[] statements = {
                "ALTER TABLE titles ADD COLUMN poster_url VARCHAR(600) NULL AFTER poster_path",
                "ALTER TABLE titles ADD COLUMN source VARCHAR(20) NOT NULL DEFAULT 'LOCAL' AFTER poster_url",
                "ALTER TABLE titles ADD COLUMN external_id VARCHAR(255) NULL AFTER source",
                "ALTER TABLE titles ADD COLUMN popularity INT NOT NULL DEFAULT 0 AFTER external_id",
                "ALTER TABLE titles ADD COLUMN genres VARCHAR(200) NULL AFTER popularity",
                "ALTER TABLE titles ADD COLUMN details_loaded TINYINT(1) NOT NULL DEFAULT 1 AFTER genres",
                "ALTER TABLE titles ADD CONSTRAINT uq_titles_source_external UNIQUE (source, external_id)",
                "ALTER TABLE titles ADD INDEX idx_titles_popularity (popularity)"
        };
        for (String sql : statements) {
            try (Statement st = conn.createStatement()) {
                st.execute(sql);
            }
        }
    }

    private static void runScript(Connection conn, String resource) throws SQLException {
        for (String sql : readStatements(resource)) {
            try (Statement st = conn.createStatement()) {
                st.execute(sql);
            }
        }
    }

    static List<String> readStatements(String resource) {
        String script;
        try (InputStream in = DatabaseInitializer.class.getResourceAsStream(resource)) {
            if (in == null) throw new DataAccessException("Missing SQL resource " + resource);
            script = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DataAccessException("Could not read SQL resource " + resource, e);
        }
        StringBuilder cleaned = new StringBuilder();
        for (String line : script.split("\\R")) {
            if (!line.trim().startsWith("--")) cleaned.append(line).append('\n');
        }
        List<String> statements = new ArrayList<>();
        for (String part : cleaned.toString().split(";\\s*(\\n|$)")) {
            if (!part.isBlank()) statements.add(part.trim());
        }
        return statements;
    }

    private static int count(Connection conn, String sql) throws SQLException {
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private record DemoEntry(String title, String status, int watched, int rating,
                             boolean favorite, String review, int daysAgo) {
    }

    private static final DemoEntry[] DEMO_ENTRIES = {
            new DemoEntry("Lovely Runner", "WATCHING", 7, 10, true,
                    "Sun-jae and Im Sol broke my heart in the best way. The time-travel twists keep every episode fresh.", 2),
            new DemoEntry("Queen of Tears", "WATCHING", 10, 0, false, null, 5),
            new DemoEntry("Hospital Playlist", "WATCHING", 4, 9, false, null, 9),
            new DemoEntry("Crash Landing on You", "COMPLETED", 16, 9, true,
                    "Funny, romantic and surprisingly emotional. The village ladies stole every scene.", 40),
            new DemoEntry("Reply 1988", "COMPLETED", 20, 10, true,
                    "The most comforting drama ever made. It feels like coming home.", 60),
            new DemoEntry("Extraordinary Attorney Woo", "COMPLETED", 16, 9, false, null, 35),
            new DemoEntry("Hometown Cha-Cha-Cha", "COMPLETED", 16, 8, false, null, 30),
            new DemoEntry("Parasite", "COMPLETED", 0, 10, true,
                    "A perfect film. The tone shift in the second half is unforgettable.", 50),
            new DemoEntry("Train to Busan", "COMPLETED", 0, 8, false, null, 45),
            new DemoEntry("The Handmaiden", "COMPLETED", 0, 9, false, null, 25),
            new DemoEntry("Goblin", "ON_HOLD", 9, 8, false, null, 20),
            new DemoEntry("Little Forest", "ON_HOLD", 0, 0, false, null, 15),
            new DemoEntry("Squid Game", "DROPPED", 3, 6, false,
                    "Well made but too intense for my taste right now.", 18),
            new DemoEntry("Moving", "PLAN_TO_WATCH", 0, 0, false, null, 3),
            new DemoEntry("Mr. Sunshine", "PLAN_TO_WATCH", 0, 0, false, null, 4),
            new DemoEntry("Signal", "PLAN_TO_WATCH", 0, 0, false, null, 6),
            new DemoEntry("Decision to Leave", "PLAN_TO_WATCH", 0, 0, false, null, 1),
            new DemoEntry("Exhuma", "PLAN_TO_WATCH", 0, 0, false, null, 7),
    };

    private static void seedDemoAccount(Connection conn) throws SQLException {
        conn.setAutoCommit(false);
        try {
            int userId;
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO users (full_name, username, email, password_hash, created_at) VALUES (?, ?, ?, ?, NOW() - INTERVAL 90 DAY)",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, "Demo Viewer");
                ps.setString(2, DEMO_USERNAME);
                ps.setString(3, "demo@twomuchdrama.com");
                ps.setString(4, PasswordUtil.hash(DEMO_PASSWORD));
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    keys.next();
                    userId = keys.getInt(1);
                }
            }
            for (DemoEntry d : DEMO_ENTRIES) {
                Integer titleId = findCatalogTitle(conn, d.title());
                if (titleId == null) continue;
                exec(conn, "INSERT INTO watchlist (user_id, title_id, status, date_added) VALUES (?, ?, ?, NOW() - INTERVAL ? DAY)",
                        userId, titleId, d.status(), d.daysAgo());
                if (d.watched() > 0) {
                    exec(conn, "INSERT INTO episode_progress (user_id, title_id, watched_episodes) VALUES (?, ?, ?)",
                            userId, titleId, d.watched());
                }
                if (d.rating() > 0) {
                    exec(conn, "INSERT INTO ratings (user_id, title_id, rating) VALUES (?, ?, ?)", userId, titleId, d.rating());
                }
                if (d.favorite()) {
                    exec(conn, "INSERT INTO favorites (user_id, title_id) VALUES (?, ?)", userId, titleId);
                }
                if (d.review() != null) {
                    exec(conn, "INSERT INTO reviews (user_id, title_id, review_text, review_date) VALUES (?, ?, ?, NOW() - INTERVAL ? DAY)",
                            userId, titleId, d.review(), Math.max(0, d.daysAgo() - 1));
                }
            }
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    private static Integer findCatalogTitle(Connection conn, String title) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT title_id FROM titles WHERE title = ? AND created_by IS NULL")) {
            ps.setString(1, title);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : null;
            }
        }
    }

    private static void exec(Connection conn, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            ps.executeUpdate();
        }
    }
}
