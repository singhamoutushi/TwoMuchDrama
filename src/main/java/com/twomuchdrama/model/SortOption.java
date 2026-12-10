package com.twomuchdrama.model;

import java.util.Comparator;

public enum SortOption {
    TITLE_ASC("Title (A → Z)", Comparator.comparing(e -> e.getContent().getTitle(), String.CASE_INSENSITIVE_ORDER)),
    TITLE_DESC("Title (Z → A)", Comparator.comparing((WatchlistEntry e) -> e.getContent().getTitle(), String.CASE_INSENSITIVE_ORDER).reversed()),
    YEAR_NEWEST("Release year (newest)", Comparator.comparingInt((WatchlistEntry e) -> e.getContent().getReleaseYear()).reversed()),
    YEAR_OLDEST("Release year (oldest)", Comparator.comparingInt(e -> e.getContent().getReleaseYear())),
    RATING_HIGH("My rating (highest)", Comparator.comparingInt(WatchlistEntry::getRatingValue).reversed()),
    RATING_LOW("My rating (lowest)", Comparator.comparingInt(WatchlistEntry::getRatingValue)),
    RECENTLY_ADDED("Recently added", Comparator.comparing(WatchlistEntry::getDateAdded).reversed());

    private final String label;
    private final Comparator<WatchlistEntry> comparator;

    SortOption(String label, Comparator<WatchlistEntry> comparator) {
        this.label = label;

        this.comparator = comparator.thenComparing(e -> e.getContent().getTitle(), String.CASE_INSENSITIVE_ORDER);
    }

    public Comparator<WatchlistEntry> getComparator() {
        return comparator;
    }

    @Override
    public String toString() {
        return label;
    }
}
