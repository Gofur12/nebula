package dev.nebula.client.music.lyrics;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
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
    /** Shares one provider request among simultaneous callers for the same recording. */
    private final Map<String, CompletableFuture<LyricsDocument>> inFlight = new LinkedHashMap<>();
    private volatile boolean closed;

    public CompletableFuture<LyricsDocument> fetch(String title, String artist, long durationMs) {
        String safeTitle = clean(title);
        String safeArtist = clean(artist);
        if (safeTitle.isEmpty() || closed) {
            return CompletableFuture.completedFuture(empty());
        }
        // Duration is part of the identity: live/remix/album versions can share a title
        // and artist while requiring a different lyric match.
        long durationBucket = durationMs > 0L ? Math.round(durationMs / 5000.0) : 0L;
        String key = normalize(safeTitle) + "|" + normalize(safeArtist) + "|" + durationBucket;
        synchronized (cache) {
            if (closed) return CompletableFuture.completedFuture(empty());
            CacheEntry entry = cache.get(key);
            if (entry != null && entry.expiresAtMs > System.currentTimeMillis()) {
                return CompletableFuture.completedFuture(entry.document);
            }
            if (entry != null) cache.remove(key);
            CompletableFuture<LyricsDocument> pending = inFlight.get(key);
            if (pending != null) return pending;

            CompletableFuture<LyricsDocument> request = CompletableFuture.supplyAsync(() -> {
                if (closed) return empty();
                LyricsDocument document = request(safeTitle, safeArtist, durationMs);
                long ttl = document.isEmpty() ? NEGATIVE_TTL_MS : POSITIVE_TTL_MS;
                synchronized (cache) {
                    if (!closed) cache.put(key, new CacheEntry(document,
                            System.currentTimeMillis() + ttl));
                }
                return document;
            }, workers);
            inFlight.put(key, request);
            request.whenComplete((document, failure) -> {
                synchronized (cache) {
                    inFlight.remove(key, request);
                }
            });
            return request;
        }
    }

    private volatile String musixmatchToken;
    private volatile long musixmatchTokenAt;

    private LyricsDocument request(String title, String artist, long durationMs) {
        LyricsDocument lrclib = empty();
        try {
            String query = "track_name=" + encode(title) + "&artist_name=" + encode(artist);
            String body = getText(ENDPOINT + "?" + query, Map.of(
                    "Accept", "application/json",
                    "User-Agent", "NebulaClient/1.0 (Minecraft lyrics)"));
            if (body != null) {
                lrclib = select(JsonParser.parseString(body).getAsJsonArray(), title, artist, durationMs);
                if (!lrclib.isEmpty() && lrclib.synchronizedLyrics()) return lrclib;
            }
        } catch (Exception ignored) {
            // Continue to the source providers if LRCLIB is unavailable.
        }

        LyricsDocument netease = requestNetease(title, artist, durationMs);
        if (!netease.isEmpty()) return netease;

        LyricsDocument musixmatch = requestMusixmatch(title, artist, durationMs);
        if (!musixmatch.isEmpty()) return musixmatch;
        return lrclib;
    }

    /** NetEase provider flow ported from LyricsZymu: match title/artist/duration, then YRC or LRC. */
    private LyricsDocument requestNetease(String title, String artist, long durationMs) {
        try {
            String query = encode(title + " " + artist);
            String searchBody = getText("https://music.163.com/api/search/get?s=" + query
                    + "&type=1&limit=10", Map.of(
                    "Referer", "https://music.163.com/",
                    "Cookie", "appver=1.5.0.75771; os=pc",
                    "User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/124.0 Safari/537.36"));
            if (searchBody == null) return empty();

            JsonObject root = JsonParser.parseString(searchBody).getAsJsonObject();
            if (!root.has("result") || !root.getAsJsonObject("result").has("songs")) return empty();
            String wantedTitle = normalize(title).replace(" ", "");
            String wantedArtist = normalize(artist).replace(" ", "");
            long selectedId = -1L;
            long selectedDuration = durationMs;
            double bestScore = Double.POSITIVE_INFINITY;
            for (JsonElement element : root.getAsJsonObject("result").getAsJsonArray("songs")) {
                if (!element.isJsonObject()) continue;
                JsonObject song = element.getAsJsonObject();
                String candidateTitle = normalize(value(song, "name")).replace(" ", "");
                if (candidateTitle.isEmpty() || wantedTitle.isEmpty()
                        || !(candidateTitle.equals(wantedTitle) || candidateTitle.startsWith(wantedTitle)
                        || wantedTitle.startsWith(candidateTitle))) continue;

                StringBuilder artists = new StringBuilder();
                if (song.has("artists") && song.get("artists").isJsonArray()) {
                    for (JsonElement artistElement : song.getAsJsonArray("artists")) {
                        if (artistElement.isJsonObject()) artists.append(normalize(value(artistElement.getAsJsonObject(), "name"))).append('|');
                    }
                }
                boolean artistMatch = wantedArtist.isEmpty()
                        || matchesArtist(artists.toString(), wantedArtist);
                long candidateDuration = longNumber(song, "duration");
                long difference = durationMs > 0L && candidateDuration > 0L
                        ? Math.abs(candidateDuration - durationMs) : 0L;
                if (durationMs > 0L && candidateDuration > 0L && difference > 3000L) continue;
                double score = (candidateTitle.equals(wantedTitle) ? 0.0 : 20.0)
                        + (artistMatch ? 0.0 : 50.0) + difference / 250.0;
                if (score < bestScore) {
                    bestScore = score;
                    selectedId = longNumber(song, "id");
                    if (candidateDuration > 0L) selectedDuration = candidateDuration;
                }
            }
            if (selectedId <= 0L || bestScore >= 50.0) return empty();

            String lyricBody = getText("https://music.163.com/api/song/lyric/v1?id=" + selectedId
                    + "&cp=false&tv=0&lv=1&rv=0&kv=1&yv=0&ytv=0&yrv=0", Map.of(
                    "Referer", "https://music.163.com/",
                    "Cookie", "appver=1.5.0.75771; os=pc",
                    "User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/124.0 Safari/537.36"));
            if (lyricBody == null) return empty();
            JsonObject lyricRoot = JsonParser.parseString(lyricBody).getAsJsonObject();
            if (lyricRoot.has("yrc") && lyricRoot.get("yrc").isJsonObject()) {
                String yrc = value(lyricRoot.getAsJsonObject("yrc"), "lyric");
                LyricsDocument parsed = LyricsParser.parseYrc(yrc, "NetEase YRC", selectedDuration);
                if (parsed.lines().size() >= 3) return parsed;
            }
            if (lyricRoot.has("lrc") && lyricRoot.get("lrc").isJsonObject()) {
                String lrc = value(lyricRoot.getAsJsonObject("lrc"), "lyric");
                String cleaned = removeCreditLines(lrc);
                LyricsDocument parsed = LyricsParser.parseLrc(cleaned, "NetEase", selectedDuration);
                if (parsed.lines().size() >= 3) return parsed;
            }
        } catch (Exception ignored) {
            // Provider errors are isolated; the next provider remains available.
        }
        return empty();
    }

    /** Musixmatch token -> matcher -> richsync, with synced LRC subtitle fallback. */
    private LyricsDocument requestMusixmatch(String title, String artist, long durationMs) {
        try {
            JsonObject matchBody = musixmatchCall("matcher.track.get", Map.of(
                    "q_artist", artist, "q_track", title));
            if (matchBody == null || !matchBody.has("track")) return empty();
            JsonObject track = matchBody.getAsJsonObject("track");
            String candidateTitle = normalize(value(track, "track_name"));
            String candidateArtist = normalize(value(track, "artist_name"));
            String wantedTitle = normalize(title);
            String wantedArtist = normalize(artist);
            if (wantedTitle.isEmpty() || !(candidateTitle.equals(wantedTitle)
                    || candidateTitle.startsWith(wantedTitle) || wantedTitle.startsWith(candidateTitle))
                    || (!wantedArtist.isEmpty() && (candidateArtist.isEmpty()
                    || (!candidateArtist.contains(wantedArtist)
                    && !wantedArtist.contains(candidateArtist))))) return empty();

            long candidateDuration = Math.round(number(track, "track_length") * 1000.0);
            if (durationMs > 0L && candidateDuration > 0L
                    && Math.abs(durationMs - candidateDuration) > 3000L) return empty();
            String trackId = value(track, "track_id");
            if (trackId.isEmpty()) return empty();
            long matchedDuration = durationMs > 0L ? durationMs : candidateDuration;

            if (intValue(track, "has_richsync") == 1) {
                JsonObject richBody = musixmatchCall("track.richsync.get", Map.of("track_id", trackId));
                if (richBody != null && richBody.has("richsync")
                        && richBody.get("richsync").isJsonObject()) {
                    String richsync = value(richBody.getAsJsonObject("richsync"), "richsync_body");
                    LyricsDocument parsed = LyricsParser.parseRichsync(richsync, "Musixmatch", matchedDuration);
                    if (parsed.lines().size() >= 3) return parsed;
                }
            }

            if (intValue(track, "has_subtitles") == 1) {
                JsonObject subtitleBody = musixmatchCall("track.subtitle.get", Map.of(
                        "track_id", trackId, "subtitle_format", "lrc"));
                if (subtitleBody != null && subtitleBody.has("subtitle")
                        && subtitleBody.get("subtitle").isJsonObject()) {
                    String lrc = value(subtitleBody.getAsJsonObject("subtitle"), "subtitle_body");
                    LyricsDocument parsed = LyricsParser.parseLrc(lrc, "Musixmatch LRC", matchedDuration);
                    if (parsed.lines().size() >= 3) return parsed;
                }
            }
        } catch (Exception ignored) {
            // Authentication/rate-limit/provider errors must not break lyrics lookup.
        }
        return empty();
    }

    private JsonObject musixmatchCall(String method, Map<String, String> parameters) throws Exception {
        for (int attempt = 0; attempt < 2; attempt++) {
            String token = getMusixmatchToken(attempt > 0);
            if (token == null) return null;
            java.util.LinkedHashMap<String, String> query = new java.util.LinkedHashMap<>(parameters);
            query.put("app_id", "web-desktop-app-v1.0");
            query.put("usertoken", token);
            query.put("t", Long.toString(System.nanoTime(), 36));
            StringBuilder url = new StringBuilder("https://apic-desktop.musixmatch.com/ws/1.1/")
                    .append(method).append('?');
            boolean first = true;
            for (Map.Entry<String, String> entry : query.entrySet()) {
                if (!first) url.append('&');
                first = false;
                url.append(encode(entry.getKey())).append('=').append(encode(entry.getValue()));
            }
            String response = getText(url.toString(), Map.of(
                    "Accept", "application/json", "Cookie", "AWSELBCORS=0; AWSELB=0"));
            if (response == null) return null;
            JsonObject message = JsonParser.parseString(response).getAsJsonObject().getAsJsonObject("message");
            if (message == null || !message.has("header")) return null;
            int status = intValue(message.getAsJsonObject("header"), "status_code");
            if (status == 401) {
                musixmatchToken = null;
                continue;
            }
            return status == 200 && message.has("body") && message.get("body").isJsonObject()
                    ? message.getAsJsonObject("body") : null;
        }
        return null;
    }

    private String getMusixmatchToken(boolean forceRefresh) throws Exception {
        String cached = musixmatchToken;
        if (!forceRefresh && cached != null
                && System.currentTimeMillis() - musixmatchTokenAt < TimeUnit.HOURS.toMillis(6)) return cached;
        String response = getText("https://apic-desktop.musixmatch.com/ws/1.1/token.get?app_id="
                + encode("web-desktop-app-v1.0") + "&t=" + Long.toString(System.nanoTime(), 36),
                Map.of("Accept", "application/json", "Cookie", "AWSELBCORS=0; AWSELB=0"));
        if (response == null) return null;
        JsonObject message = JsonParser.parseString(response).getAsJsonObject().getAsJsonObject("message");
        if (message == null || !message.has("header")
                || intValue(message.getAsJsonObject("header"), "status_code") != 200
                || !message.has("body") || !message.get("body").isJsonObject()) return null;
        String token = value(message.getAsJsonObject("body"), "user_token");
        if (token.isEmpty() || token.startsWith("UpgradeOnly")) return null;
        musixmatchToken = token;
        musixmatchTokenAt = System.currentTimeMillis();
        return token;
    }

    private static String getText(String address, Map<String, String> headers) throws Exception {
        java.net.URI target = java.net.URI.create(address);
        // Lyrics providers are fixed HTTPS endpoints. Do not follow a provider redirect
        // to plaintext HTTP or an URL carrying embedded credentials.
        for (int redirect = 0; redirect <= 4; redirect++) {
            if (!"https".equalsIgnoreCase(target.getScheme())
                    || target.getHost() == null || target.getUserInfo() != null) return null;

            HttpURLConnection connection = null;
            try {
                connection = (HttpURLConnection) target.toURL().openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(4000);
                connection.setReadTimeout(5000);
                connection.setInstanceFollowRedirects(false);
                headers.forEach(connection::setRequestProperty);
                int status = connection.getResponseCode();
                if (status == 301 || status == 302 || status == 303
                        || status == 307 || status == 308) {
                    String location = connection.getHeaderField("Location");
                    if (location == null || location.isBlank() || redirect == 4) return null;
                    target = target.resolve(location);
                    continue;
                }
                if (status != HttpURLConnection.HTTP_OK) return null;

                int declaredLength = connection.getContentLength();
                if (declaredLength > 1_000_000) return null;
                try (InputStream stream = connection.getInputStream();
                     ByteArrayOutputStream body = new ByteArrayOutputStream(
                             declaredLength > 0 ? declaredLength : 8192)) {
                    byte[] buffer = new byte[8192];
                    int count;
                    while ((count = stream.read(buffer)) != -1) {
                        if (body.size() + count > 1_000_000) return null;
                        body.write(buffer, 0, count);
                    }
                    return body.toString(StandardCharsets.UTF_8);
                }
            } finally {
                if (connection != null) connection.disconnect();
            }
        }
        return null;
    }

    private static String removeCreditLines(String input) {
        StringBuilder cleaned = new StringBuilder();
        for (String line : input.replace("\r", "").split("\n")) {
            String content = line.replaceAll("^(\\[[^\\]]*\\])+", "").trim();
            String lower = content.toLowerCase(Locale.ROOT);
            if (content.matches(".*[\\u4e00-\\u9fff].*[:：].*")
                    || lower.matches("\\s*(lyrics|lyricist|lyrics by|composer|producer|arranger|written by|mixed by|mastered by|recorded by|backing vocals?|vocals?|music|guitar|bass|drums|piano|strings)\\s*[:：].*")) continue;
            cleaned.append(line).append('\n');
        }
        return cleaned.toString();
    }

    private static long longNumber(JsonObject object, String key) {
        try { return object.get(key).getAsLong(); } catch (Exception ignored) { return -1L; }
    }

    private static int intValue(JsonObject object, String key) {
        try { return object.get(key).getAsInt(); } catch (Exception ignored) { return 0; }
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
                // A large duration mismatch usually means a different recording
                // (for example, a live or remix version) with the same title.
                if (difference > 12_000L) continue;
                score += Math.max(0.0, 2.0 - difference / 6000.0);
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


    /** Matches complete normalized artist phrases, not arbitrary substrings. */
    private static boolean matchesArtist(String candidates, String wanted) {
        for (String candidate : candidates.split("\\|")) {
            String normalized = candidate.trim();
            if (normalized.isEmpty()) continue;
            if (normalized.equals(wanted)
                    || (" " + normalized + " ").contains(" " + wanted + " ")
                    || (" " + wanted + " ").contains(" " + normalized + " ")) return true;
        }
        return false;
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
        synchronized (cache) {
            cache.clear();
            inFlight.clear();
        }
    }

    private record CacheEntry(LyricsDocument document, long expiresAtMs) {}
}