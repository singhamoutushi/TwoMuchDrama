package com.twomuchdrama.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Collectors;

public class Watchlist {
    private static final Random RANDOM = new Random();

    private final List<WatchlistEntry> entries = new ArrayList<>();

    public Watchlist() {
    }

    public Watchlist(List<WatchlistEntry> entries) {
        if (entries != null) this.entries.addAll(entries);
    }

    public void add(WatchlistEntry entry) {
        if (contains(entry.getContent().getId())) {
            throw new IllegalStateException(entry.getContent().getTitle() + " is already in the watchlist.");
        }
        entries.add(entry);
    }

    public boolean remove(int titleId) {
        return entries.removeIf(e -> e.getContent().getId() == titleId);
    }

    public boolean contains(int titleId) {
        return find(titleId).isPresent();
    }

    public Optional<WatchlistEntry> find(int titleId) {
        return entries.stream().filter(e -> e.getContent().getId() == titleId).findFirst();
    }

    public List<WatchlistEntry> getAll() {
        return Collections.unmodifiableList(entries);
    }

    public int size() {
        return entries.size();
    }

    public boolean isEmpty() {
        return entries.isEmpty();
    }

    public List<WatchlistEntry> filter(WatchStatus status) {
        return filter(null, null, status, SortOption.TITLE_ASC);
    }

    public List<WatchlistEntry> filter(ContentType type) {
        return filter(null, type, null, SortOption.TITLE_ASC);
    }

    public List<WatchlistEntry> filter(String query, ContentType type, WatchStatus status, SortOption sort) {
        return entries.stream()
                .filter(e -> type == null || e.getContent().getContentType() == type)
                .filter(e -> status == null || e.getStatus() == status)
                .filter(e -> e.getContent().matches(query))
                .sorted((sort == null ? SortOption.TITLE_ASC : sort).getComparator())
                .collect(Collectors.toList());
    }

    public Map<WatchStatus, Integer> countByStatus() {
        Map<WatchStatus, Integer> counts = new EnumMap<>(WatchStatus.class);
        for (WatchStatus s : WatchStatus.values()) counts.put(s, 0);
        for (WatchlistEntry e : entries) counts.merge(e.getStatus(), 1, Integer::sum);
        return counts;
    }

    public int count(ContentType type) {
        return (int) entries.stream().filter(e -> e.getContent().getContentType() == type).count();
    }

    public List<WatchlistEntry> getRecentlyAdded(int limit) {
        return entries.stream().sorted(SortOption.RECENTLY_ADDED.getComparator()).limit(limit).collect(Collectors.toList());
    }

    public List<WatchlistEntry> getFavorites() {
        return entries.stream().filter(WatchlistEntry::isFavorite)
                .sorted(SortOption.TITLE_ASC.getComparator()).collect(Collectors.toList());
    }

    public List<WatchlistEntry> getReviewed() {
        return entries.stream().filter(e -> e.getReview() != null)
                .sorted((a, b) -> b.getReview().getReviewDate().compareTo(a.getReview().getReviewDate()))
                .collect(Collectors.toList());
    }

    public List<WatchlistEntry> getRated() {
        return entries.stream().filter(e -> e.getRating() != null)
                .sorted(SortOption.RATING_HIGH.getComparator()).collect(Collectors.toList());
    }

    public List<WatchlistEntry> getTopRated(int limit) {
        return getRated().stream().limit(limit).collect(Collectors.toList());
    }

    public Optional<WatchlistEntry> pickRandomPlanToWatch() {
        List<WatchlistEntry> plan = filter(WatchStatus.PLAN_TO_WATCH);
        if (plan.isEmpty()) return Optional.empty();
        return Optional.of(plan.get(RANDOM.nextInt(plan.size())));
    }
}
