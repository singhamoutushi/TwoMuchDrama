package com.twomuchdrama.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class User {
    private int id;
    private String fullName;
    private String username;
    private String email;
    private String passwordHash;
    private LocalDateTime createdAt;
    private Watchlist watchlist = new Watchlist();

    public User(String fullName, String username, String email, String passwordHash) {
        setFullName(fullName);
        setUsername(username);
        setEmail(email);
        this.passwordHash = passwordHash;
        this.createdAt = LocalDateTime.now();
    }

    public User(int id, String fullName, String username, String email, String passwordHash, LocalDateTime createdAt) {
        this(fullName, username, email, passwordHash);
        this.id = id;
        this.createdAt = createdAt == null ? LocalDateTime.now() : createdAt;
    }

    public String getInitials() {
        String[] parts = fullName.trim().split("\\s+");
        String first = parts[0].substring(0, 1);
        String last = parts.length > 1 ? parts[parts.length - 1].substring(0, 1) : "";
        return (first + last).toUpperCase();
    }

    public String getFirstName() {
        return fullName.trim().split("\\s+")[0];
    }

    public String getMemberSince() {
        return createdAt.format(DateTimeFormatter.ofPattern("MMMM yyyy"));
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        if (fullName == null || fullName.isBlank()) throw new IllegalArgumentException("Full name is required.");
        this.fullName = fullName.trim();
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        if (username == null || username.isBlank()) throw new IllegalArgumentException("Username is required.");
        this.username = username.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || email.isBlank()) throw new IllegalArgumentException("Email is required.");
        this.email = email.trim().toLowerCase();
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Watchlist getWatchlist() {
        return watchlist;
    }

    public void setWatchlist(Watchlist watchlist) {
        this.watchlist = watchlist == null ? new Watchlist() : watchlist;
    }

    @Override
    public String toString() {
        return username;
    }
}
