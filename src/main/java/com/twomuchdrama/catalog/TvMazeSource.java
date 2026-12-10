package com.twomuchdrama.catalog;

import com.twomuchdrama.model.ContentType;
import com.twomuchdrama.model.Entertainment;
import com.twomuchdrama.util.HttpUtil;
import com.twomuchdrama.util.MiniJson;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class TvMazeSource implements CatalogSource {
    private static final long REQUEST_GAP_MS = 550;
    private final String baseUrl;

    public TvMazeSource(String baseUrl) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    @Override public String getId() { return Entertainment.SOURCE_TVMAZE; }
    @Override public String getDisplayName() { return "K-Dramas (TVMaze)"; }
    @Override public ContentType getContentType() { return ContentType.DRAMA; }

    @Override
    public void sync(SyncContext ctx) throws IOException {
        int lastPage = estimateLastPage();
        int page = Math.max(0, ctx.startPage());
        int found = 0;
        while (!ctx.isCancelled()) {
            Object json;
            try {
                json = HttpUtil.getJson(baseUrl + "/shows?page=" + page);
            } catch (HttpUtil.NotFoundException end) {
                break;
            }
            List<CatalogItem> items = new ArrayList<>();
            if (json instanceof List<?> shows) {
                for (Object show : shows) {
                    CatalogItem item = toItem(show);
                    if (item != null) items.add(item);
                }
            }
            found += items.size();
            ctx.save(items, page + 1);
            int pct = lastPage > 0 ? Math.min(99, (int) ((page + 1) * 100L / (lastPage + 1))) : 50;
            ctx.progress(pct, "Scanning TVMaze page " + (page + 1) + (lastPage > 0 ? " of ~" + (lastPage + 1) : "")
                    + " · " + found + " new or updated K-Dramas");
            page++;
            HttpUtil.sleep(REQUEST_GAP_MS);
        }
    }

    private int estimateLastPage() {
        try {
            Object updates = HttpUtil.getJson(baseUrl + "/updates/shows");
            int maxId = 0;
            if (updates instanceof Map<?, ?> m) {
                for (Object k : m.keySet()) {
                    try {
                        maxId = Math.max(maxId, Integer.parseInt(k.toString()));
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
            HttpUtil.sleep(REQUEST_GAP_MS);
            return maxId / 250;
        } catch (IOException e) {
            return 0;
        }
    }

    static CatalogItem toItem(Object show) {
        if (!"Korean".equalsIgnoreCase(MiniJson.str(show, "language"))) return null;
        if (!"Scripted".equalsIgnoreCase(MiniJson.str(show, "type"))) return null;
        String name = MiniJson.str(show, "name");
        String premiered = MiniJson.str(show, "premiered");
        if (name == null || name.isBlank() || premiered == null || premiered.length() < 4) return null;
        int year;
        try {
            year = Integer.parseInt(premiered.substring(0, 4));
        } catch (NumberFormatException e) {
            return null;
        }
        if (year < Entertainment.MIN_YEAR) return null;

        List<String> genreList = new ArrayList<>();
        for (Object g : MiniJson.arr(show, "genres")) if (g instanceof String gs) genreList.add(gs);
        String poster = MiniJson.str(MiniJson.obj(show, "image"), "medium");
        int weight = MiniJson.integer(show, "weight", 0);
        double rating = MiniJson.decimal(MiniJson.obj(show, "rating"), "average", 0);
        int runtime = MiniJson.integer(show, "averageRuntime", MiniJson.integer(show, "runtime", 0));

        return new CatalogItem(
                Entertainment.SOURCE_TVMAZE,
                MiniJson.str(show, "id"),
                ContentType.DRAMA,
                CatalogItem.cut(name, 200),
                null,
                GenreMapper.primary(genreList),
                CatalogItem.cut(String.join(", ", genreList), 200),
                year,
                null,
                runtime > 0 ? runtime : null,
                CatalogItem.cut(stripHtml(MiniJson.str(show, "summary")), 4000),
                poster,
                weight * 100 + (int) Math.round(rating * 10),
                false);
    }

    @Override
    public TitleDetails loadDetails(String showId) throws IOException {
        Object show = HttpUtil.getJson(baseUrl + "/shows/" + HttpUtil.encode(showId) + "?embed[]=episodes&embed[]=akas");
        Map<String, Object> embedded = MiniJson.obj(show, "_embedded");
        int episodes = 0;
        for (Object ep : MiniJson.arr(embedded, "episodes")) {
            String type = MiniJson.str(ep, "type");
            if (type == null || type.equals("regular")) episodes++;
        }
        String korean = null;
        for (Object aka : MiniJson.arr(embedded, "akas")) {
            String akaName = MiniJson.str(aka, "name");
            if (akaName != null && containsHangul(akaName)) {
                korean = akaName;
                break;
            }
        }
        String poster = MiniJson.str(MiniJson.obj(show, "image"), "medium");
        return new TitleDetails(episodes > 0 ? episodes : null, null, korean,
                stripHtml(MiniJson.str(show, "summary")), poster);
    }

    static boolean containsHangul(String s) {
        return s.chars().anyMatch(c -> c >= 0xAC00 && c <= 0xD7A3);
    }

    static String stripHtml(String html) {
        if (html == null) return null;
        return html.replaceAll("<[^>]+>", "").replace("&amp;", "&").replace("&quot;", "\"")
                .replace("&#39;", "'").replace("&nbsp;", " ").replaceAll("\\s+", " ").trim();
    }
}
