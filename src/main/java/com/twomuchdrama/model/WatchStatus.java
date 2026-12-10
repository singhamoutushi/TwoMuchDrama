package com.twomuchdrama.model;

import java.awt.Color;

public enum WatchStatus {
    WATCHING("Currently Watching", "▶", new Color(0xE0607E)),
    COMPLETED("Completed", "✓", new Color(0x6FCF97)),
    PLAN_TO_WATCH("Plan to Watch", "☰", new Color(0x7FA7E8)),
    ON_HOLD("On Hold", "❚❚", new Color(0xF2C46D)),
    DROPPED("Dropped", "✕", new Color(0x9A8C98));

    private final String displayName;
    private final String symbol;
    private final Color color;

    WatchStatus(String displayName, String symbol, Color color) {
        this.displayName = displayName;
        this.symbol = symbol;
        this.color = color;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getSymbol() {
        return symbol;
    }

    public Color getColor() {
        return color;
    }

    public static WatchStatus fromDatabase(String value) {
        return WatchStatus.valueOf(value.trim().toUpperCase());
    }

    @Override
    public String toString() {
        return displayName;
    }
}
