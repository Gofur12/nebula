package dev.nebula.client.music.lyrics;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Asynchronous LRCLIB adapter. Network access is isolated from Minecraft's client/render thread.
 * Positive and negative results are cached briefly to avoid repeated provider requests.
 */
public final class LyricsService implements AutoCloseable {
    private static final int MAX_CACHE_ENTRIES = 64;
    private static final long POSITIVE_TTL_MS = TimeUnit.MINUTES.toMillis(30);
    private static final long NEGATIVE_TTL_MS = TimeUnit.MINUTES.toMillis(2);
    private static final String ENDPOINT = "https://lrclib.net/api/search";

    private final ExecutorService workers = Executors.newFixedThreadPool(2, task -> {
        Thread thread = new Thread(task, "Nebula-Lyrics");
        thread.setDaemon(true);
        return thread;
    });
    private final Map<String, CacheEntry> cache = new LinkedHashMap<>(32, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, CacheEntry> eldest) {
            return size() > MAX_CACHE_ENTRIES;
        }
    };
    private volatile boolean closed;

    public CompletableFuture<LyricsDocument> fetch(String title, String artist, long durationMs) {
        String safeTitle = clean(title);
        String safeArtist = clean(artist);
        if (safeTitle.isEmpty() || closed) {
            return CompletableFuture.completedFuture(empty());
        }
        String key = normalize(safeTitle) + "|" + normalize(safeArtist);
        synchronized (cache) {
            CacheEntry entry = cache.get(key);
            if (entry != null && entry.expiresAtMs > System.currentTimeMillis()) {
                return CompletableFuture.completedFuture(entry.document);
            }
            if (entry != null) cache.remove(key);
        }
        return CompletableFuture.supplyAsync(() -> {
            if (closed) return empty();
            LyricsDocument document = request(safeTitle, safeArtist, durationMs);
            long ttl = document.isEmpty() ? NEGATIVE_TTL_MS : POSITIVE_TTL_MS;
            synchronized (cache) {
                if (!closed) cache.put(key, new CacheEntry(document, System.currentTimeMillis() + ttl));
            }
            return document;
        }, workers);
    }

    private LyricsDocument request(String title, String artist, long durationMs) {
        HttpURLConnection connection = null;
        try {
            String query = "track_name=" + encode(title) + "&artist_name=" + encode(artist);
            connection = (HttpURLConnection) java.net.URI.create(ENDPOINT + "?" + query).toURL().openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(4000);
            connection.setReadTimeout(5000);
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("User-Agent", "NebulaClient/1.0 (Minecraft lyrics)");
            int status = connection.getResponseCode();
            if (status != HttpURLConnection.HTTP_OK) return empty();
            try (InputStream stream = connection.getInputStream();
                 BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                StringBuilder body = new StringBuilder();
                char[] buffer = new char[4096];
                int count;
                while ((count = reader.read(buffer)) >= 0) {
                    body.append(buffer, 0, count);
                    if (body.length() > 1_000_000) return empty();
                }
                return select(JsonParser.parseString(body.toString()).getAsJsonArray(), title, artist, durationMs);
            }
        } catch (Exception ignored) {
            return empty();
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private LyricsDocument select(JsonArray results, String title, String artist, long durationMs) {
        JsonObject best = null;
        double bestScore = Double.NEGATIVE_INFINITY;
        for (JsonElement element : results) {
            if (!element.isJsonObject()) continue;
            JsonObject item = element.getAsJsonObject();
            String candidateTitle = value(item, "trackName");
            String candidateArtist = value(item, "artistName");
            if (candidateTitle.isEmpty()) continue;
            double score = similarity(normalize(title), normalize(candidateTitle)) * 5.0;
            if (!artist.isEmpty() && !candidateArtist.isEmpty()) {
                score += similarity(normalize(artist), normalize(candidateArtist)) * 3.0;
            }
            long candidateDuration = Math.round(number(item, "duration") * 1000.0);
            if (durationMs > 0 && candidateDuration > 0) {
                long difference = Math.abs(durationMs - candidateDuration);
                if (difference > 12_000L) score -= 5.0;
                else score += Math.max(0.0, 2.0 - difference / 6000.0);
            }
            if (!value(item, "syncedLyrics").isEmpty()) score += 1.5;
            else if (!value(item, "plainLyrics").isEmpty()) score += 0.2;
            if (score > bestScore) {
                bestScore = score;
                best = item;
            }
        }
        if (best == null || bestScore < 4.0) return empty();

        String synced = value(best, "syncedLyrics");
        if (!synced.isEmpty()) {
            LyricsDocument parsed = LyricsParser.parseLrc(synced, "LRCLIB", durationMs);
            if (!parsed.isEmpty()) return parsed;
        }

        String plain = value(best, "plainLyrics");
        if (plain.isEmpty()) return empty();
        String[] lines = plain.replace("\r", "").split("\n");
        java.util.ArrayList<LyricsLine> estimated = new java.util.ArrayList<>();
        long step = durationMs > 0 && lines.length > 0
                ? Math.max(1200L, durationMs / lines.length) : 3000L;
        long position = 0L;
        for (String line : lines) {
            String text = line.trim();
            if (text.isEmpty()) continue;
            estimated.add(new LyricsLine(estimated.size(), text, position, position + step, java.util.List.of()));
            position += step;
        }
        return new LyricsDocument(estimated, false, "LRCLIB (unsynced)", durationMs);
    }

    private static double similarity(String left, String right) {
        if (left.equals(right)) return 1.0;
        if (left.isEmpty() || right.isEmpty()) return 0.0;
        if (left.contains(right) || right.contains(left)) return 0.82;
        int distance = levenshtein(left, right);
        return Math.max(0.0, 1.0 - (double) distance / Math.max(left.length(), right.length()));
    }

    private static int levenshtein(String a, String b) {
        int[] previous = new int[b.length() + 1];
        int[] current = new int[b.length() + 1];
        for (int j = 0; j <= b.length(); j++) previous[j] = j;
        for (int i = 1; i <= a.length(); i++) {
            current[0] = i;
            for (int j = 1; j <= b.length(); j++) {
                int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                current[j] = Math.min(Math.min(current[j - 1] + 1, previous[j] + 1), previous[j - 1] + cost);
            }
            int[] swap = previous; previous = current; current = swap;
        }
        return previous[b.length()];
    }

    private static String value(JsonObject object, String key) {
        JsonElement value = object.get(key);
        return value == null || value.isJsonNull() ? "" : value.getAsString().trim();
    }

    private static double number(JsonObject object, String key) {
        try { return object.get(key).getAsDouble(); } catch (Exception ignored) { return 0.0; }
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim();
    }

    private static String normalize(String value) {
        return java.text.Normalizer.normalize(value.toLowerCase(Locale.ROOT), java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").replaceAll("[^\\p{L}\\p{N}]+", " ").trim();
    }

    private static LyricsDocument empty() {
        return new LyricsDocument(java.util.List.of(), false, "", 0L);
    }

    public void clearCache() {
        synchronized (cache) { cache.clear(); }
    }

    @Override
    public void close() {
        closed = true;
        workers.shutdownNow();
        clearCache();
    }

    private record CacheEntry(LyricsDocument document, long expiresAtMs) {}
}