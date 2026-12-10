package com.twomuchdrama.dao;

public class FavoriteDAO extends BaseDAO {
    public void add(int userId, int titleId) {
        executeUpdate("INSERT IGNORE INTO favorites (user_id, title_id) VALUES (?, ?)", userId, titleId);
    }

    public void remove(int userId, int titleId) {
        executeUpdate("DELETE FROM favorites WHERE user_id = ? AND title_id = ?", userId, titleId);
    }
}
