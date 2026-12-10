package com.twomuchdrama.util;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.StringJoiner;

public final class HttpUtil {
    public static final String USER_AGENT =
            "TwoMuchDrama/2.0 (Java desktop K-drama tracker; university project)";

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    private HttpUtil() {
    }

    public static class NotFoundException extends IOException {
        public NotFoundException(String url) {
            super("Not found: " + url);
        }
    }

    public static String getText(String url) throws IOException {
        IOException last = null;
        for (int attempt = 1; attempt <= 4; attempt++) {
            try {
                HttpResponse<String> r = CLIENT.send(request(url), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
                int code = r.statusCode();
                if (code == 200) return r.body();
                if (code == 404) throw new NotFoundException(url);
                if (code == 429 || code >= 500) {
                    last = new IOException("HTTP " + code + " from " + host(url));
                    sleep(1500L * attempt);
                    continue;
                }
                throw new IOException("HTTP " + code + " from " + host(url));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IOException("Interrupted", e);
            } catch (NotFoundException e) {
                throw e;
            } catch (IOException e) {
                last = e;
                sleep(1000L * attempt);
            }
        }
        throw last;
    }

    public static byte[] getBytes(String url) throws IOException {
        IOException last = null;
        for (int attempt = 1; attempt <= 3; attempt++) {
            boolean retry = true;
            try {
                HttpResponse<byte[]> r = CLIENT.send(request(url), HttpResponse.BodyHandlers.ofByteArray());
                int code = r.statusCode();
                if (code == 200) return r.body();
                last = new IOException("HTTP " + code + " for image from " + host(url));
                retry = code == 429 || code >= 500;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IOException("Interrupted", e);
            } catch (IOException e) {
                last = e;
            }
            if (!retry) throw last;
            sleep(1500L * attempt);
        }
        throw last;
    }

    public static Object getJson(String url) throws IOException {
        String body = getText(url);
        try {
            return MiniJson.parse(body);
        } catch (IllegalArgumentException e) {
            throw new IOException("Invalid JSON from " + host(url) + ": " + e.getMessage(), e);
        }
    }

    public static String url(String base, Map<String, String> params) {
        StringJoiner j = new StringJoiner("&");
        params.forEach((k, v) -> j.add(encode(k) + "=" + encode(v)));
        return base + (base.contains("?") ? "&" : "?") + j;
    }

    public static String encode(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }

    public static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static HttpRequest request(String url) {
        return HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(25))
                .header("User-Agent", USER_AGENT)
                .header("Accept", "*/*")
                .GET().build();
    }

    private static String host(String url) {
        try {
            return URI.create(url).getHost();
        } catch (IllegalArgumentException e) {
            return url;
        }
    }
}
