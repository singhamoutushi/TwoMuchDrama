package com.twomuchdrama.model;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class UserStatistics {
    private final Map<WatchStatus, Integer> statusCounts = new EnumMap<>(WatchStatus.class);
    private final Map<String, Integer> genreCounts = new LinkedHashMap<>();
    private int totalTracked;
    private int totalDramas;
    private int totalMovies;
    private int dramasCompleted;
    private int moviesWatched;
    private int episodesWatched;
    private int estimatedMinutesWatched;
    private double averageRating;
    private int ratedCount;
    private int reviewCount;
    private int favoriteCount;
    private String favoriteGenre;
    private String highestRatedDrama;
    private int highestRatedDramaScore;
    private String highestRatedMovie;
    private int highestRatedMovieScore;

    public UserStatistics() {
        for (WatchStatus s : WatchStatus.values()) statusCounts.put(s, 0);
    }

    public Map<WatchStatus, Integer> getStatusCounts() {
        return statusCounts;
    }

    public int getStatusCount(WatchStatus status) {
        return statusCounts.getOrDefault(status, 0);
    }

    public void setStatusCount(WatchStatus status, int count) {
        statusCounts.put(status, count);
    }

    public Map<String, Integer> getGenreCounts() {
        return genreCounts;
    }

    public int getTotalTracked() { return totalTracked; }
    public void setTotalTracked(int v) { totalTracked = v; }
    public int getTotalDramas() { return totalDramas; }
    public void setTotalDramas(int v) { totalDramas = v; }
    public int getTotalMovies() { return totalMovies; }
    public void setTotalMovies(int v) { totalMovies = v; }
    public int getDramasCompleted() { return dramasCompleted; }
    public void setDramasCompleted(int v) { dramasCompleted = v; }
    public int getMoviesWatched() { return moviesWatched; }
    public void setMoviesWatched(int v) { moviesWatched = v; }
    public int getEpisodesWatched() { return episodesWatched; }
    public void setEpisodesWatched(int v) { episodesWatched = v; }
    public int getEstimatedMinutesWatched() { return estimatedMinutesWatched; }
    public void setEstimatedMinutesWatched(int v) { estimatedMinutesWatched = v; }
    public double getAverageRating() { return averageRating; }
    public void setAverageRating(double v) { averageRating = v; }
    public int getRatedCount() { return ratedCount; }
    public void setRatedCount(int v) { ratedCount = v; }
    public int getReviewCount() { return reviewCount; }
    public void setReviewCount(int v) { reviewCount = v; }
    public int getFavoriteCount() { return favoriteCount; }
    public void setFavoriteCount(int v) { favoriteCount = v; }
    public String getFavoriteGenre() { return favoriteGenre; }
    public void setFavoriteGenre(String v) { favoriteGenre = v; }
    public String getHighestRatedDrama() { return highestRatedDrama; }
    public void setHighestRatedDrama(String v) { highestRatedDrama = v; }
    public int getHighestRatedDramaScore() { return highestRatedDramaScore; }
    public void setHighestRatedDramaScore(int v) { highestRatedDramaScore = v; }
    public String getHighestRatedMovie() { return highestRatedMovie; }
    public void setHighestRatedMovie(String v) { highestRatedMovie = v; }
    public int getHighestRatedMovieScore() { return highestRatedMovieScore; }
    public void setHighestRatedMovieScore(int v) { highestRatedMovieScore = v; }

    public String getFormattedWatchTime() {
        int minutes = estimatedMinutesWatched;
        int days = minutes / (60 * 24);
        int hours = (minutes / 60) % 24;
        int mins = minutes % 60;
        if (days > 0) return days + "d " + hours + "h";
        if (hours > 0) return hours + "h " + mins + "m";
        return mins + "m";
    }
}
