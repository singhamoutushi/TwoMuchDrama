package com.twomuchdrama.util;

import com.twomuchdrama.model.ContentType;
import com.twomuchdrama.model.Entertainment;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class PosterResolver {
    private static final String TVMAZE_SEARCH = "https://api.tvmaze.com/search/shows?q=";
    private static final String WIKI_API = "https://en.wikipedia.org/w/api.php?";
    private static final long MIN_GAP_MS = 350;
    private static final Map<String, String> RESOLVED = new ConcurrentHashMap<>();
    private static final Object THROTTLE = new Object();
    private static long lastCall;

    private PosterResolver() {
    }

    public static boolean isLookup(String url) {
        return url != null && (url.startsWith(TVMAZE_SEARCH) || url.startsWith(WIKI_API));
    }

    public static String linkFor(Entertainment e) {
        if (e == null || e.getTitle() == null) return null;
        String name = e.getEnglishTitle() != null && !e.getEnglishTitle().isBlank() ? e.getEnglishTitle() : e.getTitle();
        return linkFor(e.getContentType(), name, e.getReleaseYear());
    }

    public static String linkFor(ContentType type, String title, int year) {
        if (type == ContentType.DRAMA) {
            return TVMAZE_SEARCH + encode(title) + "#year=" + year;
        }
        return wikiSearch(title + " " + year + " South Korean film");
    }

    public static String resolve(String url) throws IOException {
        if (!isLookup(url)) return url;
        String cached = RESOLVED.get(url);
        if (cached != null) return cached;
        String image = url.startsWith(TVMAZE_SEARCH) ? fromTvMaze(url) : fromWikipedia(url);
        if (image == null) throw new IOException("No poster found for " + url);
        RESOLVED.put(url, image);
        return image;
    }

    private static String fromTvMaze(String url) throws IOException {
        int hash = url.indexOf('#');
        String request = hash >= 0 ? url.substring(0, hash) : url;
        int year = 0;
        if (hash >= 0 && url.startsWith("#year=", hash)) {
            try {
                year = Integer.parseInt(url.substring(hash + 6).trim());
            } catch (NumberFormatException ignored) {
                year = 0;
            }
        }
        String title = URLDecoder.decode(request.substring(TVMAZE_SEARCH.length()), StandardCharsets.UTF_8);
        String best = null;
        try {
            Object json = getJson(request);
            int bestScore = Integer.MIN_VALUE;
            if (json instanceof List<?> results) {
                for (Object r : results) {
                    Map<String, Object> show = MiniJson.obj(r, "show");
                    if (show == null) continue;
                    Map<String, Object> image = MiniJson.obj(show, "image");
                    String poster = MiniJson.str(image, "original");
                    if (poster == null) poster = MiniJson.str(image, "medium");
                    if (poster == null) continue;
                    int score = 0;
                    if ("Korean".equalsIgnoreCase(MiniJson.str(show, "language"))) score += 100;
                    String premiered = MiniJson.str(show, "premiered");
                    if (year > 0 && premiered != null && premiered.length() >= 4) {
                        try {
                            int diff = Math.abs(Integer.parseInt(premiered.substring(0, 4)) - year);
                            score += diff == 0 ? 50 : diff == 1 ? 30 : -diff;
                        } catch (NumberFormatException ignored) {
                            score += 0;
                        }
                    }
                    if (title.equalsIgnoreCase(MiniJson.str(show, "name"))) score += 10;
                    if (score >= 100 && score > bestScore) {
                        bestScore = score;
                        best = poster;
                    }
                }
            }
        } catch (IOException e) {
            best = null;
        }
        if (best != null) return best;
        String yearText = year > 0 ? " " + year : "";
        String wiki = fromWikipedia(wikiSearch(title + yearText + " South Korean television series"));
        if (wiki != null) return wiki;
        return fromWikipedia(wikiSearch(title + yearText + " Korean drama"));
    }

    private static String fromWikipedia(String url) throws IOException {
        Object json = getJson(url);
        Map<String, Object> pages = MiniJson.obj(MiniJson.obj(json, "query"), "pages");
        if (pages == null) return null;
        List<Object> list = new ArrayList<>(pages.values());
        list.sort(Comparator.comparingInt(p -> MiniJson.integer(p, "index", 99)));
        for (Object page : list) {
            String src = MiniJson.str(MiniJson.obj(page, "thumbnail"), "source");
            if (src != null && !src.toLowerCase().endsWith(".svg") && !src.toLowerCase().contains(".svg.")) return src;
        }
        return null;
    }

    private static String wikiSearch(String query) {
        return WIKI_API + "action=query&format=json&generator=search&gsrlimit=3&prop=pageimages"
                + "&piprop=thumbnail&pithumbsize=500&pilicense=any&gsrsearch=" + encode(query);
    }

    private static Object getJson(String url) throws IOException {
        synchronized (THROTTLE) {
            long wait = lastCall + MIN_GAP_MS - System.currentTimeMillis();
            if (wait > 0) HttpUtil.sleep(wait);
            lastCall = System.currentTimeMillis();
        }
        return HttpUtil.getJson(url);
    }

    private static String encode(String s) {
        return HttpUtil.encode(s).replace("+", "%20");
    }
}
