package com.twomuchdrama.catalog;

import com.twomuchdrama.model.ContentType;

public record CatalogItem(
        String source,
        String externalId,
        ContentType type,
        String title,
        String koreanTitle,
        String genre,
        String genres,
        int year,
        Integer episodes,
        Integer runtime,
        String description,
        String posterUrl,
        int popularity,
        boolean detailsLoaded) {
    static String cut(String s, int max) {
        if (s == null) return null;
        String t = s.trim();
        return t.length() <= max ? t : t.substring(0, max - 1) + "…";
    }
}
