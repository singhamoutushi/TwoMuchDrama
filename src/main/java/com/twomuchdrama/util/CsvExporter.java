package com.twomuchdrama.util;

import com.twomuchdrama.model.Entertainment;
import com.twomuchdrama.model.WatchlistEntry;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class CsvExporter {
    private CsvExporter() {
    }

    public static void export(List<WatchlistEntry> entries, Path file) throws IOException {
        try (BufferedWriter out = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            out.write('﻿');
            out.write("Title,Korean Title,English Title,Type,Genre,Year,Length,Status,Progress,Rating,Favorite,Date Added");
            out.newLine();
            for (WatchlistEntry e : entries) {
                Entertainment c = e.getContent();
                out.write(String.join(",",
                        csv(c.getTitle()), csv(c.getKoreanTitle()), csv(c.getEnglishTitle()),
                        csv(c.getContentType().getDisplayName()), csv(c.getGenre()),
                        String.valueOf(c.getReleaseYear()), csv(c.getLengthLabel()),
                        csv(e.getStatus().getDisplayName()), csv(e.getProgressLabel()),
                        e.getRating() == null ? "" : String.valueOf(e.getRating().getValue()),
                        e.isFavorite() ? "Yes" : "No", csv(e.getFormattedDateAdded())));
                out.newLine();
            }
        }
    }

    private static String csv(String value) {
        if (value == null) return "";
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
