package com.twomuchdrama.util;

import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class PosterStore {
    public static final Path POSTER_DIR = Path.of("posters");
    public static final Path CACHE_DIR = POSTER_DIR.resolve("cache");
    private static final int MAX_HEIGHT = 420;
    private static final int MEMORY_ITEMS = 400;
    private static final String[] EXTENSIONS = {".png", ".jpg", ".jpeg", ".gif", ".bmp"};

    private static final Map<String, BufferedImage> MEMORY = new LinkedHashMap<>(256, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, BufferedImage> eldest) {
            return size() > MEMORY_ITEMS;
        }
    };
    private static final Set<String> FAILED = ConcurrentHashMap.newKeySet();

    private static final Map<String, Long> ONLINE_FAILED = new ConcurrentHashMap<>();
    private static final long RETRY_AFTER_MS = 120_000;
    private static final Map<String, List<Runnable>> PENDING = new HashMap<>();
    private static final ExecutorService DOWNLOADS = Executors.newFixedThreadPool(6, r -> {
        Thread t = new Thread(r, "poster-download");
        t.setDaemon(true);
        return t;
    });

    private PosterStore() {
    }

    public static boolean isSupportedImage(File file) {
        String name = file.getName().toLowerCase(Locale.ROOT);
        for (String ext : EXTENSIONS) if (name.endsWith(ext)) return true;
        return false;
    }

    public static String importPoster(File source) throws IOException {
        if (source == null || !source.isFile()) throw new IOException("The selected poster file does not exist.");
        if (!isSupportedImage(source)) throw new IOException("Posters must be PNG, JPG, GIF or BMP images.");
        if (ImageIO.read(source) == null) throw new IOException("The selected file is not a readable image.");
        Files.createDirectories(POSTER_DIR);
        String safeName = System.currentTimeMillis() + "_" + source.getName().replaceAll("[^A-Za-z0-9._-]", "_");
        Path target = POSTER_DIR.resolve(safeName);
        Files.copy(source.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
        return target.toString().replace('\\', '/');
    }

    public static BufferedImage load(String path) {
        if (path == null || path.isBlank()) return null;
        synchronized (MEMORY) {
            if (MEMORY.containsKey(path)) return MEMORY.get(path);
        }
        if (FAILED.contains(path)) return null;
        BufferedImage img = null;
        try {
            File file = new File(path);
            if (file.isFile()) {
                img = ImageIO.read(file);
            } else {
                String resource = path.startsWith("/") ? path : "/images/" + Path.of(path).getFileName();
                URL url = PosterStore.class.getResource(resource);
                if (url != null) {
                    try (InputStream in = url.openStream()) {
                        img = ImageIO.read(in);
                    }
                }
            }
        } catch (IOException | RuntimeException e) {
            img = null;
        }
        if (img == null) {
            FAILED.add(path);
            return null;
        }
        img = shrink(img);
        synchronized (MEMORY) {
            MEMORY.put(path, img);
        }
        return img;
    }

    public static BufferedImage request(String url, Runnable onReady) {
        if (url == null || url.isBlank() || recentlyFailed(url)) return null;
        synchronized (MEMORY) {
            BufferedImage cached = MEMORY.get(url);
            if (cached != null) return cached;
        }
        synchronized (PENDING) {
            List<Runnable> waiting = PENDING.get(url);
            if (waiting != null) {
                if (onReady != null) waiting.add(onReady);
                return null;
            }
            List<Runnable> list = new ArrayList<>();
            if (onReady != null) list.add(onReady);
            PENDING.put(url, list);
        }
        DOWNLOADS.submit(() -> {
            BufferedImage img = readCachedOrDownload(url);
            List<Runnable> callbacks;
            synchronized (PENDING) {
                callbacks = PENDING.remove(url);
            }
            if (img == null) {
                ONLINE_FAILED.put(url, System.currentTimeMillis());
                return;
            }
            ONLINE_FAILED.remove(url);
            synchronized (MEMORY) {
                MEMORY.put(url, img);
            }
            if (callbacks != null) SwingUtilities.invokeLater(() -> callbacks.forEach(Runnable::run));
        });
        return null;
    }

    private static BufferedImage readCachedOrDownload(String url) {
        Path cached = CACHE_DIR.resolve(sha1(url) + ".img");
        try {
            byte[] bytes;
            if (Files.isRegularFile(cached)) {
                bytes = Files.readAllBytes(cached);
            } else {
                bytes = HttpUtil.getBytes(PosterResolver.resolve(url));
                Files.createDirectories(CACHE_DIR);
                Files.write(cached, bytes);
            }
            BufferedImage img = ImageIO.read(new ByteArrayInputStream(bytes));
            if (img == null) {
                Files.deleteIfExists(cached);
                return null;
            }
            return shrink(img);
        } catch (IOException | RuntimeException e) {
            AppLog.log("Poster download failed: " + url + " (" + e.getMessage() + ")");
            return null;
        }
    }

    private static boolean recentlyFailed(String url) {
        Long when = ONLINE_FAILED.get(url);
        if (when == null) return false;
        if (System.currentTimeMillis() - when > RETRY_AFTER_MS) {
            ONLINE_FAILED.remove(url);
            return false;
        }
        return true;
    }

    private static BufferedImage shrink(BufferedImage img) {
        if (img.getHeight() <= MAX_HEIGHT) return toRgb(img);
        int w = (int) Math.round(img.getWidth() * (MAX_HEIGHT / (double) img.getHeight()));
        BufferedImage out = new BufferedImage(Math.max(1, w), MAX_HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(img, 0, 0, w, MAX_HEIGHT, null);
        g.dispose();
        return out;
    }

    private static BufferedImage toRgb(BufferedImage img) {
        if (img.getType() == BufferedImage.TYPE_INT_RGB) return img;
        BufferedImage out = new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = out.createGraphics();
        g.drawImage(img, 0, 0, null);
        g.dispose();
        return out;
    }

    private static String sha1(String s) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-1").digest(s.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : d) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            return Integer.toHexString(s.hashCode());
        }
    }
}
