package com.twomuchdrama.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Review {
    public static final int MAX_LENGTH = 5000;
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("d MMM yyyy");

    private int id;
    private int userId;
    private int titleId;
    private String text;
    private LocalDateTime reviewDate;

    public Review(String text) {
        setText(text);
        this.reviewDate = LocalDateTime.now();
    }

    public Review(int id, int userId, int titleId, String text, LocalDateTime reviewDate) {
        setText(text);
        this.id = id;
        this.userId = userId;
        this.titleId = titleId;
        this.reviewDate = reviewDate == null ? LocalDateTime.now() : reviewDate;
    }

    public String getExcerpt(int maxChars) {
        if (text.length() <= maxChars) return text;
        return text.substring(0, Math.max(0, maxChars - 1)).trim() + "…";
    }

    public String getFormattedDate() {
        return reviewDate.format(DATE_FORMAT);
    }

    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public int getTitleId() {
        return titleId;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("A review cannot be empty.");
        }
        if (text.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("A review can be at most " + MAX_LENGTH + " characters.");
        }
        this.text = text.trim();
    }

    public LocalDateTime getReviewDate() {
        return reviewDate;
    }
}
