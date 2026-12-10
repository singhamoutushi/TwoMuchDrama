package com.twomuchdrama.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class WatchlistEntry {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("d MMM yyyy");

    private int id;
    private int userId;
    private final Entertainment content;
    private WatchStatus status;
    private LocalDateTime dateAdded;
    private int watchedEpisodes;
    private Rating rating;
    private Review review;
    private boolean favorite;

    public WatchlistEntry(Entertainment content, WatchStatus status) {
        if (content == null) throw new IllegalArgumentException("Content is required.");
        this.content = content;
        this.status = status == null ? WatchStatus.PLAN_TO_WATCH : status;
        this.dateAdded = LocalDateTime.now();
    }

    public WatchlistEntry(int id, int userId, Entertainment content, WatchStatus status, LocalDateTime dateAdded) {
        this(content, status);
        this.id = id;
        this.userId = userId;
        this.dateAdded = dateAdded == null ? LocalDateTime.now() : dateAdded;
    }

    public boolean isEpisodeTrackable() {
        return content instanceof EpisodeTrackable;
    }

    public EpisodeTrackable getTrackable() {
        return content instanceof EpisodeTrackable t ? t : null;
    }

    public int getProgressPercent() {
        if (getTrackable() != null) return getTrackable().getProgressPercent(watchedEpisodes);
        return status == WatchStatus.COMPLETED ? 100 : 0;
    }

    public String getProgressLabel() {
        if (getTrackable() != null) return getTrackable().getProgressLabel(watchedEpisodes);
        return status == WatchStatus.COMPLETED ? "Watched" : content.getLengthLabel();
    }

    public int getRemainingEpisodes() {
        return getTrackable() == null ? 0 : getTrackable().getRemainingEpisodes(watchedEpisodes);
    }

    public boolean canMarkCompleted() {
        return getTrackable() != null && getTrackable().isFinished(watchedEpisodes) && status != WatchStatus.COMPLETED;
    }

    public int getRatingValue() {
        return rating == null ? 0 : rating.getValue();
    }

    public String getFormattedDateAdded() {
        return dateAdded.format(DATE_FORMAT);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public Entertainment getContent() {
        return content;
    }

    public WatchStatus getStatus() {
        return status;
    }

    public void setStatus(WatchStatus status) {
        if (status == null) throw new IllegalArgumentException("Status is required.");
        this.status = status;
    }

    public LocalDateTime getDateAdded() {
        return dateAdded;
    }

    public int getWatchedEpisodes() {
        return watchedEpisodes;
    }

    public void setWatchedEpisodes(int watchedEpisodes) {
        this.watchedEpisodes = getTrackable() == null ? 0 : getTrackable().clampWatched(watchedEpisodes);
    }

    public Rating getRating() {
        return rating;
    }

    public void setRating(Rating rating) {
        this.rating = rating;
    }

    public Review getReview() {
        return review;
    }

    public void setReview(Review review) {
        this.review = review;
    }

    public boolean isFavorite() {
        return favorite;
    }

    public void setFavorite(boolean favorite) {
        this.favorite = favorite;
    }

    @Override
    public String toString() {
        return content.getTitle() + " [" + status.getDisplayName() + "]";
    }
}
