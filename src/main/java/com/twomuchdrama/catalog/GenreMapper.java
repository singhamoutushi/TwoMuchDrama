package com.twomuchdrama.catalog;

import java.util.List;
import java.util.Locale;

final class GenreMapper {
    private static final String[][] PRIORITY = {
            {"romantic comedy", "Romantic Comedy"},
            {"romance", "Romance"},
            {"romantic", "Romance"},
            {"thriller", "Thriller"},
            {"horror", "Horror"},
            {"zombie", "Horror"},
            {"crime", "Crime"},
            {"gangster", "Crime"},
            {"mystery", "Mystery"},
            {"medical", "Medical"},
            {"legal", "Legal"},
            {"history", "Historical"},
            {"historical", "Historical"},
            {"period", "Historical"},
            {"war", "Historical"},
            {"fantasy", "Fantasy"},
            {"supernatural", "Fantasy"},
            {"science-fiction", "Sci-Fi"},
            {"science fiction", "Sci-Fi"},
            {"action", "Action"},
            {"martial arts", "Action"},
            {"comedy", "Comedy"},
            {"family", "Family"},
            {"music", "Musical"},
            {"musical", "Musical"},
            {"sports", "Sports"},
            {"animated", "Animation"},
            {"anime", "Animation"},
            {"documentary", "Documentary"},
            {"drama", "Drama"},
    };

    private GenreMapper() {
    }

    static String primary(List<String> genres) {
        return primary(String.join(" ", genres));
    }

    static String primary(String text) {
        String t = text == null ? "" : text.toLowerCase(Locale.ROOT);
        for (String[] p : PRIORITY) {
            if (t.contains(p[0])) return p[1];
        }
        return "Drama";
    }
}
