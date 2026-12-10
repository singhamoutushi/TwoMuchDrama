package com.twomuchdrama.dao;

public class EpisodeProgressDAO extends BaseDAO {
    public void save(int userId, int titleId, int watchedEpisodes) {
        executeUpdate("INSERT INTO episode_progress (user_id, title_id, watched_episodes) VALUES (?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE watched_episodes = VALUES(watched_episodes)", userId, titleId, watchedEpisodes);
    }

    public void delete(int userId, int titleId) {
        executeUpdate("DELETE FROM episode_progress WHERE user_id = ? AND title_id = ?", userId, titleId);
    }
}
