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

            JsonObject response = null;
            try {
                response = fetchExact(track);
                if (response == null) response = fetchSearch(track);
            } catch (InterruptedException interrupted) {
                throw interrupted;
            } catch (Exception unavailableLrclib) {
                // Continue to NetEase rather than aborting the provider chain.
            }

            LyricsDocument document = new LyricsDocument(List.of(), "LRCLIB", false);
            if (response != null) {
                String synced = string(response, "syncedLyrics");
                String plain = string(response, "plainLyrics");
                document = !synced.isBlank()
                        ? LrcParser.parse(synced, "LRCLIB")
                        : parsePlain(plain, "LRCLIB");
            }

            // LyricsZymu 1.5 prefers NetEase rich-sync data when available,
            // while retaining LRCLIB/cache results when the provider is unavailable.
            LyricsDocument netease = fetchNetease(track);
            if (netease != null && !netease.isEmpty()
                    && (document.isEmpty() || netease.wordSynchronized())) {
                document = netease;
            }

            if (document.isEmpty()) {
                if (cached == null) publish(token, new LyricsLookupResult(key, null, LyricsFetchState.NOT_FOUND,
                        "No matching lyrics found from LRCLIB or NetEase"));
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

    private LyricsDocument fetchNetease(LyricsTrack track) {
        try {
            String searchUrl = "https://music.163.com/api/search/get?s="
                    + encode((track.artist() + " " + track.title()).trim())
                    + "&type=1&limit=10";
            HttpResponse<String> search = getNetease(searchUrl);
            if (search.statusCode() != 200 || search.body() == null) return null;
            JsonObject root = JsonParser.parseString(search.body()).getAsJsonObject();
            if (!root.has("result") || !root.get("result").isJsonObject()) return null;
            JsonObject result = root.getAsJsonObject("result");
            if (!result.has("songs") || !result.get("songs").isJsonArray()) return null;

            long bestId = -1L;
            long bestDuration = 0L;
            double bestScore = Double.MAX_VALUE;
            for (var element : result.getAsJsonArray("songs")) {
                if (!element.isJsonObject()) continue;
                JsonObject song = element.getAsJsonObject();
                String title = string(song, "name");
                if (!similar(track.title(), title)) continue;
                StringBuilder artists = new StringBuilder();
                if (song.has("artists") && song.get("artists").isJsonArray()) {
                    for (var artist : song.getAsJsonArray("artists")) {
                        if (artist.isJsonObject()) artists.append(string(artist.getAsJsonObject(), "name")).append(' ');
                    }
                }
                boolean artistMatch = track.artist().isBlank()
                        || normalize(artists.toString()).contains(normalize(track.artist()));
                if (!artistMatch) continue;
                long duration = number(song, "duration");
                long diff = track.durationMs() > 0L && duration > 0L
                        ? Math.abs(track.durationMs() - duration) : 0L;
                if (track.durationMs() > 0L && duration > 0L && diff > 3000L) continue;
                double score = diff + (normalize(title).equals(normalize(track.title())) ? 0 : 20);
                if (score < bestScore && song.has("id")) {
                    bestScore = score;
                    bestId = number(song, "id");
                    bestDuration = duration;
                }
            }
            if (bestId <= 0L) return null;

            String lyricUrl = "https://music.163.com/api/song/lyric/v1?id=" + bestId
                    + "&cp=false&tv=0&lv=1&rv=0&kv=1&yv=0&ytv=0&yrv=0";
            HttpResponse<String> lyricResponse = getNetease(lyricUrl);
            if (lyricResponse.statusCode() != 200 || lyricResponse.body() == null) return null;
            JsonObject lyricRoot = JsonParser.parseString(lyricResponse.body()).getAsJsonObject();
            if (lyricRoot.has("yrc") && lyricRoot.get("yrc").isJsonObject()) {
                String yrc = string(lyricRoot.getAsJsonObject("yrc"), "lyric");
                LyricsDocument rich = YrcParser.parse(yrc, bestDuration > 0L ? bestDuration : track.durationMs());
                if (!rich.isEmpty()) return rich;
            }
            if (lyricRoot.has("lrc") && lyricRoot.get("lrc").isJsonObject()) {
                String lrc = string(lyricRoot.getAsJsonObject("lrc"), "lyric");
                LyricsDocument synced = LrcParser.parse(lrc, "NetEase");
                if (!synced.isEmpty()) return synced;
            }
        } catch (Exception ignored) {
            // NetEase is an optional provider; keep LRCLIB/cache results if it is unavailable.
        }
        return null;
    }

    private HttpResponse<String> getNetease(String url) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(7))
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/124.0 Safari/537.36")
                .header("Referer", "https://music.163.com/")
                .header("Cookie", "appver=1.5.0.75771; os=pc")
                .GET().build();
        return http.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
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
