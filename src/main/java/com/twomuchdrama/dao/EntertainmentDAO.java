package com.twomuchdrama.dao;

import com.twomuchdrama.model.ContentType;
import com.twomuchdrama.model.Drama;
import com.twomuchdrama.model.Entertainment;
import com.twomuchdrama.model.Movie;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EntertainmentDAO extends BaseDAO {
    public Entertainment insert(Entertainment e) {
        String sql = "INSERT INTO titles (title, korean_title, english_title, content_type, genre, release_year, "
                + "description, total_episodes, runtime, poster_path, created_by) VALUES (?,?,?,?,?,?,?,?,?,?,?)";

        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            fill(ps, e);
            if (e.getCreatedBy() == null) ps.setNull(11, Types.INTEGER);
            else ps.setInt(11, e.getCreatedBy());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) e.setId(keys.getInt(1));
            }
            return e;
        } catch (SQLException ex) {
            throw error("Could not save the title", ex);
        }
    }

    public void update(Entertainment e) {
        String sql = "UPDATE titles SET title=?, korean_title=?, english_title=?, content_type=?, genre=?, release_year=?, "
                + "description=?, total_episodes=?, runtime=?, poster_path=? WHERE title_id=?";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            fill(ps, e);
            ps.setInt(11, e.getId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw error("Could not update the title", ex);
        }
    }

    public void delete(int titleId) {
        executeUpdate("DELETE FROM titles WHERE title_id = ?", titleId);
    }

    public Optional<Entertainment> findById(int titleId) {
        List<Entertainment> list = query("SELECT * FROM titles WHERE title_id = ?", titleId);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    public List<Entertainment> findCatalog() {
        return query("SELECT * FROM titles WHERE created_by IS NULL ORDER BY popularity DESC, release_year DESC, title");
    }

    public int countCatalog(ContentType type) {
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT COUNT(*) FROM titles WHERE created_by IS NULL AND content_type = ?")) {
            bind(ps, type.name());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw error("Could not count titles", ex);
        }
    }

    public List<String> findGenres(int userId) {
        List<String> genres = new ArrayList<>();
        String sql = "SELECT DISTINCT genre FROM titles WHERE created_by IS NULL OR created_by = ? ORDER BY genre";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) genres.add(rs.getString(1));
            }
        } catch (SQLException ex) {
            throw error("Could not load genres", ex);
        }
        return genres;
    }

    public Optional<Entertainment> findVisibleByTitle(int userId, String title, ContentType type) {
        String sql = "SELECT * FROM titles WHERE (created_by IS NULL OR created_by = ?) AND content_type = ? "
                + "AND (LOWER(title) = LOWER(?) OR LOWER(english_title) = LOWER(?)) ORDER BY created_by IS NULL DESC LIMIT 1";
        List<Entertainment> list = query(sql, userId, type.name(), title.trim(), title.trim());
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    private List<Entertainment> query(String sql, Object... params) {
        List<Entertainment> result = new ArrayList<>();
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(mapRow(rs));
            }
        } catch (SQLException ex) {
            throw error("Could not load titles", ex);
        }
        return result;
    }

    private static void fill(PreparedStatement ps, Entertainment e) throws SQLException {
        ps.setString(1, e.getTitle());
        ps.setString(2, e.getKoreanTitle());
        ps.setString(3, e.getEnglishTitle());
        ps.setString(4, e.getContentType().name());
        ps.setString(5, e.getGenre());
        ps.setInt(6, e.getReleaseYear());
        ps.setString(7, e.getDescription());

        if (e instanceof Drama d) {
            if (d.isLengthKnown()) ps.setInt(8, d.getTotalEpisodes());
            else ps.setNull(8, Types.INTEGER);
            ps.setNull(9, Types.INTEGER);
        } else if (e instanceof Movie m) {
            ps.setNull(8, Types.INTEGER);
            if (m.isLengthKnown()) ps.setInt(9, m.getRuntimeMinutes());
            else ps.setNull(9, Types.INTEGER);
        }
        ps.setString(10, e.getPosterPath());
    }

    public static Entertainment mapRow(ResultSet rs) throws SQLException {
        ContentType type = ContentType.fromDatabase(rs.getString("content_type"));
        Entertainment e;
        int year = Math.max(Entertainment.MIN_YEAR, rs.getInt("release_year"));
        if (type == ContentType.DRAMA) {
            int eps = rs.getInt("total_episodes");
            e = eps > 0 && eps <= Drama.MAX_EPISODES
                    ? new Drama(rs.getString("title"), rs.getString("korean_title"), rs.getString("genre"), year, eps)
                    : Drama.withUnknownEpisodes(rs.getString("title"), rs.getString("korean_title"), rs.getString("genre"), year);
        } else {
            int runtime = rs.getInt("runtime");
            e = runtime > 0 && runtime <= Movie.MAX_RUNTIME
                    ? new Movie(rs.getString("title"), rs.getString("korean_title"), rs.getString("genre"), year, runtime)
                    : Movie.withUnknownRuntime(rs.getString("title"), rs.getString("korean_title"), rs.getString("genre"), year);
        }
        e.setId(rs.getInt("title_id"));
        e.setEnglishTitle(rs.getString("english_title"));
        e.setDescription(rs.getString("description"));
        e.setPosterPath(rs.getString("poster_path"));
        int createdBy = rs.getInt("created_by");
        e.setCreatedBy(rs.wasNull() ? null : createdBy);
        e.setPosterUrl(rs.getString("poster_url"));
        e.setSource(rs.getString("source"));
        e.setExternalId(rs.getString("external_id"));
        e.setPopularity(rs.getInt("popularity"));
        e.setGenres(rs.getString("genres"));
        e.setDetailsLoaded(rs.getBoolean("details_loaded"));
        return e;
    }
}
