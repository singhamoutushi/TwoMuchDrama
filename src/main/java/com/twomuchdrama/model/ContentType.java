package com.twomuchdrama.model;

public enum ContentType {
    DRAMA("K-Drama", "▣"),
    MOVIE("K-Movie", "◉");

    private final String displayName;
    private final String icon;

    ContentType(String displayName, String icon) {
        this.displayName = displayName;
        this.icon = icon;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getIcon() {
        return icon;
    }

    public static ContentType fromDatabase(String value) {
        return ContentType.valueOf(value.trim().toUpperCase());
    }

    @Override
    public String toString() {
        return displayName;
    }
}
