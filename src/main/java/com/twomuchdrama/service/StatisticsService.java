package com.twomuchdrama.service;

import com.twomuchdrama.dao.StatisticsDAO;
import com.twomuchdrama.model.UserStatistics;
import com.twomuchdrama.model.WatchStatus;

public class StatisticsService {
    private final StatisticsDAO statisticsDAO = new StatisticsDAO();

    public UserStatistics getStatistics(int userId) {
        return statisticsDAO.load(userId);
    }

    public static int completionRate(UserStatistics s) {
        if (s.getTotalTracked() == 0) return 0;
        return (int) Math.round(s.getStatusCount(WatchStatus.COMPLETED) * 100.0 / s.getTotalTracked());
    }

    public static int dropRate(UserStatistics s) {
        if (s.getTotalTracked() == 0) return 0;
        return (int) Math.round(s.getStatusCount(WatchStatus.DROPPED) * 100.0 / s.getTotalTracked());
    }
}
