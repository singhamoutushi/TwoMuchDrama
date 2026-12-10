package com.twomuchdrama.catalog;

import com.twomuchdrama.dao.CatalogDAO;
import com.twomuchdrama.database.DatabaseConnection;
import com.twomuchdrama.exception.DataAccessException;
import com.twomuchdrama.util.AppLog;
import com.twomuchdrama.util.HttpUtil;

import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public final class CatalogSyncService {
    public static final Duration REFRESH_AFTER = Duration.ofDays(7);

    public interface Listener {
        void onProgress(String sourceName, int percent, String message);

        void onBatchSaved(String sourceName);

        void onFinished(String sourceName, boolean success, String message);
    }

    private static CatalogSyncService instance;

    private final List<CatalogSource> sources = new ArrayList<>();
    private final List<Listener> listeners = new CopyOnWriteArrayList<>();
    private final Map<String, Thread> running = new ConcurrentHashMap<>();
    private final Map<String, String> lastMessage = new ConcurrentHashMap<>();
    private final Map<String, Integer> lastPercent = new ConcurrentHashMap<>();
    private final CatalogDAO dao = new CatalogDAO();
    private volatile boolean cancelled;

    private CatalogSyncService() {
        var cfg = DatabaseConnection.getConfig();
        sources.add(new TvMazeSource(cfg.getProperty("catalog.tvmaze.url", "https://api.tvmaze.com")));
        sources.add(new WikipediaFilmSource(cfg.getProperty("catalog.wikipedia.url", "https://en.wikipedia.org/w/api.php")));
    }

    public static synchronized CatalogSyncService get() {
        if (instance == null) instance = new CatalogSyncService();
        return instance;
    }

    public List<CatalogSource> getSources() {
        return sources;
    }

    public CatalogSource sourceFor(String sourceId) {
        for (CatalogSource s : sources) if (s.getId().equals(sourceId)) return s;
        return null;
    }

    public void addListener(Listener l) {
        listeners.add(l);
    }

    public void removeListener(Listener l) {
        listeners.remove(l);
    }

    public boolean isRunning() {
        return !running.isEmpty();
    }

    public Map<String, String> getLastMessages() {
        return lastMessage;
    }

    public Map<String, Integer> getLastPercents() {
        return lastPercent;
    }

    public boolean isAutoSyncEnabled() {
        return Boolean.parseBoolean(DatabaseConnection.getConfig().getProperty("catalog.autoSync", "true"));
    }

    public static String checkConnection() {
        var cfg = DatabaseConnection.getConfig();
        String tv = cfg.getProperty("catalog.tvmaze.url", "https://api.tvmaze.com");
        String wiki = cfg.getProperty("catalog.wikipedia.url", "https://en.wikipedia.org/w/api.php");
        StringBuilder problems = new StringBuilder();
        try {
            HttpUtil.getText(tv + "/shows/1");
        } catch (IOException e) {
            problems.append("• K-Dramas (api.tvmaze.com): ").append(e.getMessage()).append('\n');
        }
        try {
            HttpUtil.getText(wiki + "?action=query&meta=siteinfo&format=json");
        } catch (IOException e) {
            problems.append("• K-Movies (en.wikipedia.org): ").append(e.getMessage()).append('\n');
        }
        if (problems.length() == 0) return null;
        AppLog.log("Connection check failed:\n" + problems);
        return "The catalogue and posters could not be downloaded because these websites cannot be reached from this computer:\n\n"
                + problems + "\nCheck your internet, VPN or firewall, then press Update catalogue on the Discover page.\n"
                + "Details are saved in logs/catalog.log";
    }

    public void startIfNeeded() {
        if (!isAutoSyncEnabled()) return;
        for (CatalogSource s : sources) {
            try {
                CatalogDAO.SyncState st = dao.loadState(s.getId());
                boolean fresh = st.completed() && st.lastRun() != null
                        && st.lastRun().isAfter(LocalDateTime.now().minus(REFRESH_AFTER));
                if (!fresh) start(s, false);
            } catch (DataAccessException e) {
                AppLog.log("Catalogue: " + e.getMessage());
            }
        }
    }

    public void startAll(boolean full) {
        for (CatalogSource s : sources) start(s, full);
    }

    private synchronized void start(CatalogSource source, boolean full) {
        if (running.containsKey(source.getId())) return;
        cancelled = false;
        Thread t = new Thread(() -> runSource(source, full), "catalog-" + source.getId());
        t.setDaemon(true);
        t.setPriority(Thread.MIN_PRIORITY);
        running.put(source.getId(), t);
        t.start();
    }

    public void cancel() {
        cancelled = true;
    }

    private void runSource(CatalogSource source, boolean full) {
        String name = source.getDisplayName();
        try {
            CatalogDAO.SyncState st = dao.loadState(source.getId());

            int start = full ? 0 : st.completed() ? Math.max(0, st.lastPage() - 2) : st.lastPage();
            final int[] reached = {start};
            source.sync(new CatalogSource.SyncContext() {
                @Override public int startPage() { return start; }

                @Override
                public void save(List<CatalogItem> items, int pageReached) {
                    dao.saveItems(items);
                    if (pageReached > 0) {
                        reached[0] = pageReached;
                        dao.saveState(source.getId(), pageReached, false, "Downloading…");
                    }
                    listeners.forEach(l -> l.onBatchSaved(name));
                }

                @Override
                public void progress(int percent, String message) {
                    lastPercent.put(name, percent);
                    lastMessage.put(name, message);
                    listeners.forEach(l -> l.onProgress(name, percent, message));
                }

                @Override public boolean isCancelled() { return cancelled; }
            });
            if (cancelled) return;
            dao.saveState(source.getId(), reached[0], true, "Up to date");
            lastPercent.put(name, 100);
            lastMessage.put(name, "Up to date");
            listeners.forEach(l -> l.onFinished(name, true, "Up to date"));
        } catch (IOException | DataAccessException e) {
            String reason = e instanceof IOException ? "no internet connection or the site is busy" : "database problem";
            String detail = e.getMessage() == null ? e.getClass().getSimpleName()
                    : e.getMessage().substring(0, Math.min(90, e.getMessage().length()));
            String msg = "Paused: " + reason + " (" + detail + ") — will continue automatically next time";
            AppLog.log("Catalogue download paused (" + name + "): " + e);
            lastMessage.put(name, msg);
            try {
                dao.saveState(source.getId(), dao.loadState(source.getId()).lastPage(), false, msg);
            } catch (DataAccessException ignored) {
            }
            listeners.forEach(l -> l.onFinished(name, false, msg));
        } finally {
            running.remove(source.getId());
        }
    }
}
