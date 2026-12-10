package com.twomuchdrama.catalog;

import com.twomuchdrama.model.ContentType;
import com.twomuchdrama.model.Entertainment;
import com.twomuchdrama.util.HttpUtil;
import com.twomuchdrama.util.MiniJson;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class WikipediaFilmSource implements CatalogSource {
    private static final String[] ROOT_CATEGORIES = {
            "Category:Korean-language films by decade",
            "Category:South Korean films by decade",
            "Category:South Korean films by genre",
            "Category:Upcoming Korean-language films",
            "Category:Korean-language films",
            "Category:South Korean films",
    };
    private static final int MAX_DEPTH = 2;
    private static final int MAX_CATEGORIES = 600;
    private static final Pattern YEAR = Pattern.compile("\\b(19[5-9]\\d|20\\d\\d)\\b");
    private static final Pattern PAREN_SUFFIX = Pattern.compile("\\s*\\([^)]*\\)\\s*$");
    private static final Pattern RUNTIME = Pattern.compile("\\|\\s*runtime\\s*=\\s*[^0-9\\n]*(\\d{2,3})");
    private static final Pattern HANGUL = Pattern.compile("\\|\\s*hangul\\s*=\\s*([^\\n|}]+)");

    private final String apiUrl;

    public WikipediaFilmSource(String apiUrl) {
        this.apiUrl = apiUrl;
    }

    @Override public String getId() { return Entertainment.SOURCE_WIKIPEDIA; }
    @Override public String getDisplayName() { return "K-Movies (Wikipedia)"; }
    @Override public ContentType getContentType() { return ContentType.MOVIE; }

    @Override
    public void sync(SyncContext ctx) throws IOException {
        ctx.progress(1, "Collecting Korean film categories from Wikipedia…");
        List<String> films = collectFilmPages(ctx);
        if (ctx.isCancelled()) return;
        int total = films.size();
        int stored = 0;
        for (int start = 0; start < total && !ctx.isCancelled(); start += 50) {
            List<String> batch = films.subList(start, Math.min(total, start + 50));
            List<CatalogItem> items = fetchBatch(batch);
            stored += items.size();
            ctx.save(items, 0);
            int pct = 20 + (int) ((start + batch.size()) * 79L / Math.max(1, total));
            ctx.progress(pct, "Loading film posters " + Math.min(total, start + 50) + " of " + total
                    + " · " + stored + " K-Movies");
            HttpUtil.sleep(120);
        }
    }

    private List<String> collectFilmPages(SyncContext ctx) throws IOException {
        Set<String> pages = new LinkedHashSet<>();
        Set<String> visited = new HashSet<>();
        Deque<String[]> queue = new ArrayDeque<>();
        for (String root : ROOT_CATEGORIES) queue.add(new String[]{root, "0"});

        while (!queue.isEmpty() && visited.size() < MAX_CATEGORIES && !ctx.isCancelled()) {
            String[] next = queue.poll();
            String category = next[0];
            int depth = Integer.parseInt(next[1]);
            if (!visited.add(category)) continue;
            String cont = null;
            do {
                Map<String, String> p = new LinkedHashMap<>();
                p.put("action", "query");
                p.put("format", "json");
                p.put("formatversion", "2");
                p.put("list", "categorymembers");
                p.put("cmtitle", category);
                p.put("cmtype", "page|subcat");
                p.put("cmlimit", "500");
                if (cont != null) p.put("cmcontinue", cont);
                Object json;
                try {
                    json = HttpUtil.getJson(HttpUtil.url(apiUrl, p));
                } catch (HttpUtil.NotFoundException e) {
                    break;
                }
                for (Object m : MiniJson.arr(MiniJson.obj(json, "query"), "categorymembers")) {
                    int ns = MiniJson.integer(m, "ns", -1);
                    String title = MiniJson.str(m, "title");
                    if (title == null) continue;
                    if (ns == 0 && isFilmArticle(title)) {
                        pages.add(title);
                    } else if (ns == 14 && depth < MAX_DEPTH && isFilmCategory(title)) {
                        queue.add(new String[]{title, String.valueOf(depth + 1)});
                    }
                }
                cont = MiniJson.str(MiniJson.obj(json, "continue"), "cmcontinue");
            } while (cont != null && !ctx.isCancelled());
            ctx.progress(Math.min(19, 1 + visited.size() / 10),
                    "Found " + pages.size() + " Korean films in " + visited.size() + " categories…");
            HttpUtil.sleep(80);
        }
        return new ArrayList<>(pages);
    }

    static boolean isFilmArticle(String title) {
        String t = title.toLowerCase(Locale.ROOT);
        return !t.startsWith("list of") && !t.startsWith("lists of") && !t.contains("filmography")
                && !t.contains("(tv series)") && !t.contains("(film series)") && !t.contains("cinema of");
    }

    static boolean isFilmCategory(String title) {
        String t = title.toLowerCase(Locale.ROOT);
        if (!t.contains("film")) return false;
        for (String bad : new String[]{"television", "series", "poster", "actor", "actress", "director", "people",
                "character", "festival", "award", "compan", "studio", "music", "score", "soundtrack",
                "screenplay", "novel", "shot in", "set in", "remade", "remakes", "based on", "featuring",
                "about", "by director", "by producer", "by writer", "by studio", "by series"}) {
            if (t.contains(bad)) return false;
        }
        return true;
    }

    private List<CatalogItem> fetchBatch(List<String> titles) throws IOException {
        Map<String, Map<String, Object>> merged = new LinkedHashMap<>();
        Map<String, String> cont = new LinkedHashMap<>();
        int guard = 0;
        do {
            Map<String, String> p = new LinkedHashMap<>();
            p.put("action", "query");
            p.put("format", "json");
            p.put("formatversion", "2");
            p.put("prop", "pageimages|pageprops|pageviews");
            p.put("piprop", "thumbnail");
            p.put("pithumbsize", "400");
            p.put("pilicense", "any");
            p.put("pilimit", "50");
            p.put("ppprop", "wikibase-shortdesc");
            p.put("pvipdays", "30");
            p.put("titles", String.join("|", titles));
            p.putAll(cont);
            Object json = HttpUtil.getJson(HttpUtil.url(apiUrl, p));
            for (Object page : MiniJson.arr(MiniJson.obj(json, "query"), "pages")) {
                String title = MiniJson.str(page, "title");
                if (title == null || !(page instanceof Map<?, ?>)) continue;
                @SuppressWarnings("unchecked")
                Map<String, Object> pm = (Map<String, Object>) page;
                merged.computeIfAbsent(title, k -> new LinkedHashMap<>()).putAll(pm);
            }
            cont.clear();
            Map<String, Object> c = MiniJson.obj(json, "continue");
            if (c != null) c.forEach((k, v) -> cont.put(k, String.valueOf(v)));
        } while (!cont.isEmpty() && ++guard < 10);

        List<CatalogItem> items = new ArrayList<>();
        for (Map.Entry<String, Map<String, Object>> e : merged.entrySet()) {
            CatalogItem item = toItem(e.getKey(), e.getValue());
            if (item != null) items.add(item);
        }
        return items;
    }

    static CatalogItem toItem(String pageTitle, Map<String, Object> page) {
        if (page.containsKey("missing") || page.containsKey("invalid")) return null;
        String shortDesc = MiniJson.str(MiniJson.obj(page, "pageprops"), "wikibase-shortdesc");
        String desc = shortDesc == null ? "" : shortDesc;
        String lower = desc.toLowerCase(Locale.ROOT);
        if (lower.contains("television") || lower.contains("tv series") || lower.contains("drama series")
                || lower.contains("actor") || lower.contains("actress") || lower.contains("director")
                || lower.contains("film series") || lower.contains("franchise")) return null;
        if (!desc.isEmpty() && !lower.contains("film") && !lower.contains("movie")) return null;

        Integer year = null;
        Matcher m = YEAR.matcher(desc);
        if (m.find()) year = Integer.parseInt(m.group(1));
        if (year == null) {
            Matcher t = YEAR.matcher(pageTitle);
            if (t.find()) year = Integer.parseInt(t.group(1));
        }
        if (year == null || year < Entertainment.MIN_YEAR) return null;

        String title = cleanTitle(pageTitle);
        String poster = MiniJson.str(MiniJson.obj(page, "thumbnail"), "source");
        long views = 0;
        Map<String, Object> pv = MiniJson.obj(page, "pageviews");
        if (pv != null) {
            for (Object v : pv.values()) if (v instanceof Number n) views += n.longValue();
        }
        String genre = GenreMapper.primary(desc.replaceAll("(?i)south korean|korean|film|movie", " "));
        return new CatalogItem(
                Entertainment.SOURCE_WIKIPEDIA,
                CatalogItem.cut(pageTitle, 255),
                ContentType.MOVIE,
                CatalogItem.cut(title, 200),
                null,
                genre,
                CatalogItem.cut(shortDesc, 200),
                year,
                null,
                null,
                null,
                poster,
                (int) Math.min(Integer.MAX_VALUE / 2, views),
                false);
    }

    static String cleanTitle(String pageTitle) {
        Matcher m = PAREN_SUFFIX.matcher(pageTitle);
        if (m.find() && m.group().toLowerCase(Locale.ROOT).contains("film")) {
            return pageTitle.substring(0, m.start()).trim();
        }
        return pageTitle;
    }

    @Override
    public TitleDetails loadDetails(String pageTitle) throws IOException {
        Map<String, String> p = new LinkedHashMap<>();
        p.put("action", "query");
        p.put("format", "json");
        p.put("formatversion", "2");
        p.put("prop", "revisions|extracts|pageimages");
        p.put("rvprop", "content");
        p.put("rvslots", "main");
        p.put("rvsection", "0");
        p.put("exintro", "1");
        p.put("explaintext", "1");
        p.put("exsentences", "4");
        p.put("piprop", "thumbnail");
        p.put("pithumbsize", "400");
        p.put("pilicense", "any");
        p.put("redirects", "1");
        p.put("titles", pageTitle);
        Object json = HttpUtil.getJson(HttpUtil.url(apiUrl, p));
        List<Object> pages = MiniJson.arr(MiniJson.obj(json, "query"), "pages");
        if (pages.isEmpty()) return new TitleDetails(null, null, null, null, null);
        Object page = pages.get(0);
        String wikitext = "";
        List<Object> revs = MiniJson.arr(page, "revisions");
        if (!revs.isEmpty()) {
            String content = MiniJson.str(MiniJson.obj(MiniJson.obj(revs.get(0), "slots"), "main"), "content");
            if (content != null) wikitext = content;
        }
        return new TitleDetails(null, parseRuntime(wikitext), parseHangul(wikitext),
                MiniJson.str(page, "extract"), MiniJson.str(MiniJson.obj(page, "thumbnail"), "source"));
    }

    static Integer parseRuntime(String wikitext) {
        Matcher m = RUNTIME.matcher(wikitext);
        if (m.find()) {
            int minutes = Integer.parseInt(m.group(1));
            if (minutes >= 20 && minutes <= 400) return minutes;
        }
        return null;
    }

    static String parseHangul(String wikitext) {
        Matcher m = HANGUL.matcher(wikitext);
        if (m.find()) {
            String h = m.group(1).replaceAll("\\[\\[|]]|\\{\\{[^}]*}}|<[^>]+>|'''", "").trim();
            if (TvMazeSource.containsHangul(h)) return h;
        }
        return null;
    }
}
