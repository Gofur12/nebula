package dev.nebula.client.visual.lyrics;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Asynchronous LRCLIB lookup adapted from LyricsZymu's LyricsFetcher flow.
 *
 * Network work is isolated from the Minecraft client thread. A monotonically increasing request
 * token prevents slow responses for an older song from replacing lyrics for the current song.
 */
public final class LyricsLookupService implements AutoCloseable {
    private static final String API = "https://lrclib.net/api";
    private static final long MAX_DURATION_MS = 15 * 60 * 1000L;

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(4))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();
    private final ExecutorService worker = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "Nebula-Lyrics-Lookup");
        thread.setDaemon(true);
        return thread;
    });
    private final AtomicLong requestSequence = new AtomicLong();

    private volatile LyricsLookupResult latest =
            new LyricsLookupResult("", null, LyricsFetchState.IDLE, "");
    private volatile boolean closed;

    public LyricsLookupResult latest() {
        return latest;
    }

    public void clear() {
        requestSequence.incrementAndGet();
        latest = new LyricsLookupResult("", null, LyricsFetchState.IDLE, "");
    }

    public void request(LyricsTrack track) {
        if (closed || track == null || track.isEmpty()) {
            clear();
            return;
        }

        String key = track.identityKey();
        LyricsLookupResult current = latest;
        if (key.equals(current.trackKey())
                && (current.state() == LyricsFetchState.SEARCHING
                || current.state() == LyricsFetchState.FOUND_SYNCED
                || current.state() == LyricsFetchState.FOUND_PLAIN
                || current.state() == LyricsFetchState.NOT_FOUND
                || current.state() == LyricsFetchState.ERROR)) {
            return;
        }

        long token = requestSequence.incrementAndGet();
        latest = new LyricsLookupResult(key, null, LyricsFetchState.SEARCHING, "Searching lyrics");
        worker.execute(() -> lookup(track, key, token));
    }

    private void lookup(LyricsTrack track, String key, long token) {
        LyricsDocument cached = LyricsCache.read(track);
        if (cached != null) {
            publish(token, new LyricsLookupResult(key, cached, LyricsFetchState.FOUND_SYNCED, "Loaded from cache"));
        }
        try {
            if (track.durationMs() > MAX_DURATION_MS) {
                if (cached == null) publish(token, new LyricsLookupResult(key, null, LyricsFetchState.NOT_FOUND,
                        "Track duration is outside the lookup limit"));
                return;
            }

            JsonObject response = fetchExact(track);
            if (response == null) {
                response = fetchSearch(track);
            }
            if (response == null) {
                if (cached == null) publish(token, new LyricsLookupResult(key, null, LyricsFetchState.NOT_FOUND,
                        "No matching lyrics found"));
                return;
            }

            String synced = string(response, "syncedLyrics");
            String plain = string(response, "plainLyrics");
            String source = "LRCLIB";

            LyricsDocument document = !synced.isBlank()
                    ? LrcParser.parse(synced, source)
                    : parsePlain(plain, source);

            if (document.isEmpty()) {
                if (cached == null) publish(token, new LyricsLookupResult(key, null, LyricsFetchState.NOT_FOUND,
                        "The provider returned no usable lyric lines"));
                return;
            }
            if (cached != null && !document.synchronizedLyrics()) return;

            LyricsFetchState state = document.synchronizedLyrics()
                    ? LyricsFetchState.FOUND_SYNCED : LyricsFetchState.FOUND_PLAIN;
            if (document.synchronizedLyrics()) LyricsCache.write(track, document);
            publish(token, new LyricsLookupResult(key, document, state, ""));
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        } catch (Exception error) {
            if (cached == null) publish(token, new LyricsLookupResult(key, null, LyricsFetchState.ERROR,
                    safeMessage(error)));
        }
    }

    private JsonObject fetchExact(LyricsTrack track) throws Exception {
        if (track.durationMs() <= 0L) return null;
        String query = API + "/get?track_name=" + encode(track.title())
                + "&artist_name=" + encode(track.artist())
                + "&duration=" + Math.round(track.durationMs() / 1000.0);
        HttpResponse<String> response = get(query);
        if (response.statusCode() == 200 && response.body() != null
                && response.body().trim().startsWith("{")) {
            return JsonParser.parseString(response.body()).getAsJsonObject();
        }
        return null;
    }

    private JsonObject fetchSearch(LyricsTrack track) throws Exception {
        String queryText = (track.title() + " " + track.artist()).trim();
        HttpResponse<String> response = get(API + "/search?q=" + encode(queryText));
        if (response.statusCode() != 200 || response.body() == null
                || !response.body().trim().startsWith("[")) {
            return null;
        }

        var array = JsonParser.parseString(response.body()).getAsJsonArray();
        JsonObject best = null;
        long bestDurationDiff = Long.MAX_VALUE;
        for (var element : array) {
            if (!element.isJsonObject()) continue;
            JsonObject candidate = element.getAsJsonObject();
            String candidateTitle = string(candidate, "trackName");
            String candidateArtist = string(candidate, "artistName");
            if (!similar(track.title(), candidateTitle) || !similar(track.artist(), candidateArtist)) {
                continue;
            }

            long durationSeconds = number(candidate, "duration");
            long durationMs = durationSeconds * 1000L;
            long diff = track.durationMs() > 0L && durationMs > 0L
                    ? Math.abs(track.durationMs() - durationMs) : 0L;
            if (track.durationMs() > 0L && durationMs > 0L && diff > 2500L) continue;
            if (diff < bestDurationDiff) {
                best = candidate;
                bestDurationDiff = diff;
            }
        }
        return best;
    }

    private HttpResponse<String> get(String url) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(7))
                .header("User-Agent", "NebulaClient/1.0 (Minecraft Fabric lyrics)")
                .GET()
                .build();
        return http.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    private static LyricsDocument parsePlain(String text, String source) {
        if (text == null || text.isBlank()) {
            return new LyricsDocument(List.of(), source, false);
        }
        List<LyricLine> lines = new ArrayList<>();
        long timestamp = 0L;
        for (String line : text.replace("\r", "").split("\n")) {
            if (!line.isBlank()) lines.add(new LyricLine(timestamp++, line));
        }
        return new LyricsDocument(lines, source, false);
    }

    private void publish(long token, LyricsLookupResult result) {
        if (!closed && requestSequence.get() == token) latest = result;
    }

    private static String string(JsonObject object, String key) {
        return object.has(key) && !object.get(key).isJsonNull()
                ? object.get(key).getAsString() : "";
    }

    private static long number(JsonObject object, String key) {
        try {
            return object.has(key) && !object.get(key).isJsonNull()
                    ? object.get(key).getAsLong() : 0L;
        } catch (RuntimeException ignored) {
            return 0L;
        }
    }

    private static String encode(String value) {
        return URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8);
    }

    private static boolean similar(String expected, String actual) {
        String a = normalize(expected);
        String b = normalize(actual);
        return !a.isEmpty() && !b.isEmpty() && (a.equals(b) || a.contains(b) || b.contains(a));
    }

    private static String normalize(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT)
                .replaceAll("[^\\p{L}\\p{N}]+", " ").trim().replaceAll("\\s+", " ");
    }

    private static String safeMessage(Exception error) {
        String message = error.getMessage();
        if (message == null || message.isBlank()) return error.getClass().getSimpleName();
        return message.length() > 120 ? message.substring(0, 120) : message;
    }

    @Override
    public void close() {
        closed = true;
        requestSequence.incrementAndGet();
        worker.shutdownNow();
    }
}
