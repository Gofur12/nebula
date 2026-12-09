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
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.regex.Pattern;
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
    private static final Pattern SPEED_VARIANT = Pattern.compile("(?i)\\b(sped\\s*up|speed\\s*up|slowed(?:\\s*(?:down|\\+|and|&)\\s*reverb)?|nightcore|daycore)\\b");

    // LyricsZymu paired cache: reuse a verified synced result when the same media
    // item is surfaced again by another playback provider.
    private static final Map<String, PairedLyrics> PAIRED_CACHE =
            java.util.Collections.synchronizedMap(new LinkedHashMap<>(64, 0.75f, true) {
                @Override protected boolean removeEldestEntry(Map.Entry<String, PairedLyrics> eldest) {
                    return size() > 64;
                }
            });
    private static final long PAIRED_CACHE_TTL_MS = 30 * 60 * 1000L;
    private static final long PAIRED_DURATION_TOLERANCE_MS = 3_000L;

    private record PairedLyrics(LyricsDocument document, long durationMs, long savedAtMs) { }

    private static String pairedKey(LyricsTrack track) {
        return (track.artist().trim() + "\\u0000" + track.title().trim())
                .toLowerCase(Locale.ROOT);
    }

    private static LyricsDocument getPairedLyrics(LyricsTrack track) {
        PairedLyrics entry = PAIRED_CACHE.get(pairedKey(track));
        if (entry == null) return null;
        long now = System.currentTimeMillis();
        if (now - entry.savedAtMs() > PAIRED_CACHE_TTL_MS) {
            PAIRED_CACHE.remove(pairedKey(track));
            return null;
        }
        long requested = track.durationMs();
        return requested > 0L && entry.durationMs() > 0L
                && Math.abs(requested - entry.durationMs()) > PAIRED_DURATION_TOLERANCE_MS
                ? null : entry.document();
    }

    private static void registerPairedLyrics(LyricsTrack track, LyricsDocument document) {
        if (track == null || document == null || !document.synchronizedLyrics() || document.isEmpty()) return;
        PAIRED_CACHE.put(pairedKey(track),
                new PairedLyrics(document, track.durationMs(), System.currentTimeMillis()));
    }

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

    private volatile String musixmatchToken;
    private volatile long musixmatchTokenAt;

    private volatile LyricsLookupResult latest =
            new LyricsLookupResult("", null, LyricsFetchState.IDLE, "");
    private volatile boolean closed;

    public LyricsLookupResult latest() {
        return latest;
    }

    public synchronized void clear() {
        requestSequence.incrementAndGet();
        latest = new LyricsLookupResult("", null, LyricsFetchState.IDLE, "");
    }

    /** Force a fresh provider lookup for the currently selected track. */
    public synchronized void retry(LyricsTrack track) {
        if (closed || track == null || track.isEmpty()) return;
        clear();
        request(track);
    }

    public synchronized void request(LyricsTrack track) {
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
        LyricsDocument cached = null;
        try {
            cached = LyricsCache.read(track);
            if (cached != null) {
                publish(token, new LyricsLookupResult(key, cached, LyricsFetchState.FOUND_SYNCED, "Loaded from cache"));
            } else {
                LyricsDocument paired = getPairedLyrics(track);
                if (paired != null) {
                    publish(token, new LyricsLookupResult(key, paired, LyricsFetchState.FOUND_SYNCED,
                            "Reused synced lyrics"));
                    return;
                }
            }
            if (!isCurrent(token)) return;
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

            // LyricsZymu 1.5 has a dedicated speed-variant path: find the original
            // recording and scale every line/word timestamp to the current track duration.
            if (!isCurrent(token)) return;
            if (document.isEmpty() && SPEED_VARIANT.matcher(track.title()).find()) {
                LyricsDocument stretched = fetchSpeedStretched(track);
                if (stretched != null && !stretched.isEmpty()) document = stretched;
            }

            if (!isCurrent(token)) return;

            // LyricsZymu 1.5 prefers NetEase rich-sync data when available,
            // while retaining LRCLIB/cache results when the provider is unavailable.
            LyricsDocument netease = fetchNetease(track);
            if (!isCurrent(token)) return;
            if (netease != null && !netease.isEmpty()
                    && (document.isEmpty() || !document.synchronizedLyrics() || netease.wordSynchronized())) {
                document = netease;
            }
            if (!document.wordSynchronized() && isCurrent(token)) {
                LyricsDocument musixmatch = fetchMusixmatch(track);
                if (!isCurrent(token)) return;
                if (musixmatch != null && !musixmatch.isEmpty()
                        && (document.isEmpty() || !document.synchronizedLyrics() || musixmatch.wordSynchronized())) {
                    document = musixmatch;
                }
            }

            if (document.isEmpty()) {
                if (cached == null) publish(token, new LyricsLookupResult(key, null, LyricsFetchState.NOT_FOUND,
                        "No matching lyrics found from LRCLIB or NetEase"));
                return;
            }
            if (cached != null && !document.synchronizedLyrics()) return;

            LyricsFetchState state = document.synchronizedLyrics()
                    ? LyricsFetchState.FOUND_SYNCED : LyricsFetchState.FOUND_PLAIN;
            if (document.synchronizedLyrics()) {
                LyricsCache.write(track, document);
                registerPairedLyrics(track, document);
            }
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
            JsonObject candidate = JsonParser.parseString(response.body()).getAsJsonObject();
            return matchesTrackMetadata(track, string(candidate, "trackName"),
                    string(candidate, "artistName"), number(candidate, "duration"))
                    ? candidate : null;
        }
        return null;
    }

    private JsonObject fetchSearch(LyricsTrack track) throws Exception {
        // Search the exact media title first, then its canonical form. This mirrors
        // LyricsZymu's speed/remix title cleanup without discarding the original query.
        java.util.LinkedHashSet<String> queries = new java.util.LinkedHashSet<>();
        String exact = (track.title() + " " + track.artist()).trim();
        String cleanedTitle = canonicalTitle(track.title());
        String cleaned = (cleanedTitle + " " + canonicalArtist(track.artist())).trim();
        if (!exact.isBlank()) queries.add(exact);
        if (!cleaned.isBlank()) queries.add(cleaned);

        // LyricsZymu also searches LRCLIB by track_name alone. Some catalog
        // entries are indexed without a useful combined artist/title query.
        List<String> searchUrls = new ArrayList<>();
        for (String queryText : queries) searchUrls.add(API + "/search?q=" + encode(queryText));
        if (!cleanedTitle.isBlank()) searchUrls.add(API + "/search?track_name=" + encode(cleanedTitle));

        JsonObject best = null;
        double bestScore = Double.MAX_VALUE;
        for (String searchUrl : searchUrls) {
            HttpResponse<String> response = get(searchUrl);
            if (response.statusCode() != 200 || response.body() == null
                    || !response.body().trim().startsWith("[")) continue;

            var array = JsonParser.parseString(response.body()).getAsJsonArray();
            for (var element : array) {
                if (!element.isJsonObject()) continue;
                JsonObject candidate = element.getAsJsonObject();
                String candidateTitle = string(candidate, "trackName");
                String candidateArtist = string(candidate, "artistName");
                double titleScore = titleMatchScore(track.title(), candidateTitle);
                if (titleScore >= 1000.0) continue;
                if (!track.artist().isBlank() && !similarArtist(track.artist(), candidateArtist)) continue;

                long durationMs = number(candidate, "duration") * 1000L;
                long durationDiff = track.durationMs() > 0L && durationMs > 0L
                        ? Math.abs(track.durationMs() - durationMs) : 0L;
                if (track.durationMs() > 0L && durationMs > 0L && durationDiff > 3000L) continue;

                // Duration dominates ranking; exact/canonical title wins close matches.
                double score = durationDiff + titleScore * 1200.0;
                if (score < bestScore) {
                    best = candidate;
                    bestScore = score;
                }
            }
        }
        return best;
    }

    private LyricsDocument fetchSpeedStretched(LyricsTrack track) {
        if (track.durationMs() <= 0L) return null;
        try {
            String originalTitle = canonicalTitle(track.title());
            String originalArtist = canonicalArtist(track.artist());
            String searchText = (originalTitle + " " + originalArtist).trim();
            String query = API + "/search?q=" + encode(searchText);
            HttpResponse<String> response = get(query);
            if (response.statusCode() != 200 || response.body() == null
                    || !response.body().trim().startsWith("[")) return null;

            JsonObject best = null;
            double bestScore = Double.MAX_VALUE;
            double bestRatio = 1.0;
            for (var item : JsonParser.parseString(response.body()).getAsJsonArray()) {
                if (!item.isJsonObject()) continue;
                JsonObject candidate = item.getAsJsonObject();
                String candidateTitle = string(candidate, "trackName");
                String candidateArtist = string(candidate, "artistName");
                String synced = string(candidate, "syncedLyrics");
                long sourceDuration = Math.round(number(candidate, "duration") * 1000.0);
                if (synced.isBlank() || sourceDuration <= 0L
                        || SPEED_VARIANT.matcher(candidateTitle).find()) continue;
                String expected = normalize(originalTitle);
                String actual = normalize(candidateTitle);
                String artist = normalize(originalArtist);
                String actualArtist = normalize(candidateArtist);
                if (expected.isBlank() || !(actual.equals(expected)
                        || actual.startsWith(expected) || expected.startsWith(actual))) continue;
                if (!artist.isBlank() && (actualArtist.isBlank()
                        || !(actualArtist.equals(artist) || actualArtist.contains(artist)
                        || artist.contains(actualArtist)))) continue;
                double ratio = (double) track.durationMs() / sourceDuration;
                if (ratio < 0.55 || ratio > 1.6) continue;
                double score = (actual.equals(expected) ? 0.0 : 10.0)
                        + (artist.isBlank() || actualArtist.equals(artist) ? 0.0 : 2.0);
                if (score < bestScore) {
                    best = candidate;
                    bestScore = score;
                    bestRatio = ratio;
                }
            }
            if (best == null) return null;
            LyricsDocument source = LrcParser.parse(string(best, "syncedLyrics"), "LRCLIB");
            if (source.isEmpty() || !source.synchronizedLyrics()) return null;
            List<LyricLine> scaled = new ArrayList<>(source.lines().size());
            for (LyricLine line : source.lines()) {
                List<LyricWord> words = new ArrayList<>(line.words().size());
                for (LyricWord word : line.words()) {
                    words.add(new LyricWord(Math.round(word.startMs() * bestRatio),
                            Math.round(word.endMs() * bestRatio), word.text()));
                }
                scaled.add(new LyricLine(Math.round(line.timeMs() * bestRatio), line.text(), words));
            }
            return new LyricsDocument(scaled, "LRCLIB (stretched)", true);
        } catch (Exception ignored) {
            return null;
        }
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
                        || similarArtist(track.artist(), artists.toString());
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
                if (rich.lines().size() >= 3 && compatibleScript(track.title(), track.artist(), rich)) return rich;
            }
            if (lyricRoot.has("lrc") && lyricRoot.get("lrc").isJsonObject()) {
                String lrc = cleanNeteaseLrc(string(lyricRoot.getAsJsonObject("lrc"), "lyric"));
                LyricsDocument synced = LrcParser.parse(lrc, "NetEase");
                if (synced.lines().size() >= 3 && compatibleScript(track.title(), track.artist(), synced)) return synced;
            }
        } catch (Exception ignored) {
            // NetEase is an optional provider; keep LRCLIB/cache results if it is unavailable.
        }
        return null;
    }

    private static String cleanNeteaseLrc(String source) {
        if (source == null || source.isBlank()) return "";
        StringBuilder cleaned = new StringBuilder();
        for (String line : source.replace("\r", "").split("\n")) {
            String text = line.replaceFirst("^(\\[[^\\]]*\\])+", "").trim();
            if (text.matches(".*[\\p{IsHan}].*[:：].*")) continue;
            if (text.matches("(?i)\\s*(lyrics?|lyricist|lyrics by|composer|producer|arranger|written by|mixed by|mastered by|recorded by|backing vocals?|vocals?|music|guitar|bass|drums|piano|strings)\\s*[:：].*")) continue;
            cleaned.append(line).append('\n');
        }
        return cleaned.toString();
    }

    private static boolean compatibleScript(String title, String artist, LyricsDocument document) {
        String metadata = title + " " + artist;
        int latin = 0;
        int other = 0;
        for (int cp : metadata.codePoints().toArray()) {
            if (!Character.isLetter(cp)) continue;
            if (Character.UnicodeScript.of(cp) == Character.UnicodeScript.LATIN) latin++;
            else other++;
        }
        if (latin == 0 || other > latin) return true;
        int lyricLatin = 0;
        int lyricOther = 0;
        for (LyricLine line : document.lines()) {
            for (int cp : line.text().codePoints().toArray()) {
                if (!Character.isLetter(cp)) continue;
                if (Character.UnicodeScript.of(cp) == Character.UnicodeScript.LATIN) lyricLatin++;
                else lyricOther++;
            }
        }
        int total = lyricLatin + lyricOther;
        return total == 0 || lyricOther <= total * 0.5;
    }

    private LyricsDocument fetchMusixmatch(LyricsTrack track) {
        try {
            JsonObject match = musixmatchCall("matcher.track.get",
                    Map.of("q_artist", track.artist(), "q_track", track.title()));
            if (match == null || !match.has("track") || !match.get("track").isJsonObject()) return null;
            JsonObject song = match.getAsJsonObject("track");
            String title = string(song, "track_name");
            String artist = string(song, "artist_name");
            if (!similar(track.title(), title)
                    || (!track.artist().isBlank() && !similar(track.artist(), artist))) return null;
            long duration = Math.round(number(song, "track_length") * 1000.0);
            if (track.durationMs() > 0L && duration > 0L
                    && Math.abs(track.durationMs() - duration) > 3_000L) return null;
            String trackId = string(song, "track_id");
            if (trackId.isBlank()) return null;

            if (number(song, "has_richsync") == 1L) {
                JsonObject rich = musixmatchCall("track.richsync.get", Map.of("track_id", trackId));
                if (rich != null && rich.has("richsync") && rich.get("richsync").isJsonObject()) {
                    String body = string(rich.getAsJsonObject("richsync"), "richsync_body");
                    LyricsDocument parsed = parseMusixmatchRichsync(body);
                    if (!parsed.isEmpty() && parsed.lines().size() >= 3) return parsed;
                }
            }
            if (number(song, "has_subtitles") == 1L) {
                JsonObject subtitle = musixmatchCall("track.subtitle.get",
                        Map.of("track_id", trackId, "subtitle_format", "lrc"));
                if (subtitle != null && subtitle.has("subtitle") && subtitle.get("subtitle").isJsonObject()) {
                    String body = string(subtitle.getAsJsonObject("subtitle"), "subtitle_body");
                    LyricsDocument parsed = LrcParser.parse(body, "Musixmatch");
                    if (!parsed.isEmpty()) return parsed;
                }
            }
        } catch (Exception ignored) {
            // Musixmatch is optional; never replace valid cached/provider lyrics with an error.
        }
        return null;
    }

    private JsonObject musixmatchCall(String method, Map<String, String> parameters) throws Exception {
        for (int attempt = 0; attempt < 2; attempt++) {
            String token = getMusixmatchToken(attempt > 0);
            if (token == null) return null;
            Map<String, String> query = new LinkedHashMap<>(parameters);
            query.put("app_id", "web-desktop-app-v1.0");
            query.put("usertoken", token);
            query.put("t", Long.toString(System.nanoTime(), 36));
            StringBuilder url = new StringBuilder("https://apic-desktop.musixmatch.com/ws/1.1/")
                    .append(method).append('?');
            boolean first = true;
            for (var entry : query.entrySet()) {
                if (!first) url.append('&');
                first = false;
                url.append(encode(entry.getKey())).append('=').append(encode(entry.getValue()));
            }
            HttpRequest request = HttpRequest.newBuilder(URI.create(url.toString()))
                    .timeout(Duration.ofSeconds(7))
                    .header("User-Agent", "Mozilla/5.0")
                    .header("Cookie", "AWSELBCORS=0; AWSELB=0")
                    .GET().build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() != 200 || response.body() == null) return null;
            JsonObject message = JsonParser.parseString(response.body()).getAsJsonObject()
                    .getAsJsonObject("message");
            if (message == null || !message.has("header")) return null;
            long status = number(message.getAsJsonObject("header"), "status_code");
            if (status == 401L) {
                musixmatchToken = null;
                continue;
            }
            if (status == 200L && message.has("body") && message.get("body").isJsonObject()) {
                return message.getAsJsonObject("body");
            }
            return null;
        }
        return null;
    }

    private String getMusixmatchToken(boolean refresh) throws Exception {
        String cached = musixmatchToken;
        if (!refresh && cached != null && System.currentTimeMillis() - musixmatchTokenAt < 21_600_000L) {
            return cached;
        }
        String url = "https://apic-desktop.musixmatch.com/ws/1.1/token.get?app_id=web-desktop-app-v1.0&t="
                + Long.toString(System.nanoTime(), 36);
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(7))
                .header("User-Agent", "Mozilla/5.0")
                .header("Cookie", "AWSELBCORS=0; AWSELB=0")
                .GET().build();
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() != 200 || response.body() == null) return null;
        JsonObject message = JsonParser.parseString(response.body()).getAsJsonObject().getAsJsonObject("message");
        if (message == null || !message.has("header")
                || number(message.getAsJsonObject("header"), "status_code") != 200L
                || !message.has("body") || !message.get("body").isJsonObject()) return null;
        String token = string(message.getAsJsonObject("body"), "user_token");
        if (token.isBlank() || token.startsWith("UpgradeOnly")) return null;
        musixmatchToken = token;
        musixmatchTokenAt = System.currentTimeMillis();
        return token;
    }

    private static LyricsDocument parseMusixmatchRichsync(String json) {
        if (json == null || json.isBlank()) return new LyricsDocument(List.of(), "Musixmatch", true);
        try {
            var rows = JsonParser.parseString(json).getAsJsonArray();
            List<LyricLine> lines = new ArrayList<>();
            for (var row : rows) {
                if (!row.isJsonObject()) continue;
                JsonObject item = row.getAsJsonObject();
                double lineStart = item.has("ts") ? item.get("ts").getAsDouble() : 0.0;
                double lineEnd = item.has("te") ? item.get("te").getAsDouble() : lineStart + 5.0;
                // Reject invalid intervals before converting provider seconds to milliseconds.
                if (!Double.isFinite(lineStart) || !Double.isFinite(lineEnd)
                        || lineStart < 0.0 || lineEnd < lineStart || lineEnd > 900.0
                        || !item.has("l") || !item.get("l").isJsonArray()) continue;
                List<String> tokens = new ArrayList<>();
                List<Long> starts = new ArrayList<>();
                StringBuilder token = new StringBuilder();
                long tokenStart = -1L;
                for (var part : item.getAsJsonArray("l")) {
                    if (!part.isJsonObject()) continue;
                    JsonObject word = part.getAsJsonObject();
                    String chunk = string(word, "c");
                    double offset = word.has("o") ? word.get("o").getAsDouble() : 0.0;
                    if (!Double.isFinite(offset) || offset < 0.0 || lineStart + offset > lineEnd) continue;
                    if (chunk.isBlank()) {
                        flushMusixmatchToken(tokens, starts, token, tokenStart);
                        tokenStart = -1L;
                        continue;
                    }
                    if (tokenStart < 0L) tokenStart = Math.round((lineStart + offset) * 1000.0);
                    token.append(chunk.strip());
                    if (chunk.endsWith(" ")) {
                        flushMusixmatchToken(tokens, starts, token, tokenStart);
                        tokenStart = -1L;
                    }
                }
                flushMusixmatchToken(tokens, starts, token, tokenStart);
                if (tokens.isEmpty()) continue;
                long endMs = Math.round(lineEnd * 1000.0);
                List<LyricWord> words = new ArrayList<>();
                StringBuilder fallbackText = new StringBuilder();
                for (int i = 0; i < tokens.size(); i++) {
                    long startMs = starts.get(i);
                    long wordEnd = i + 1 < starts.size() ? starts.get(i + 1) : endMs;
                    words.add(new LyricWord(startMs, Math.max(startMs + 60L, wordEnd), tokens.get(i)));
                    if (fallbackText.length() > 0) fallbackText.append(' ');
                    fallbackText.append(tokens.get(i));
                }
                String text = item.has("x") && !item.get("x").isJsonNull()
                        ? item.get("x").getAsString().trim() : fallbackText.toString();
                if (!text.isBlank()) lines.add(new LyricLine(Math.round(lineStart * 1000.0), text, words));
            }
            return new LyricsDocument(lines, "Musixmatch", true);
        } catch (RuntimeException ignored) {
            return new LyricsDocument(List.of(), "Musixmatch", true);
        }
    }

    private static void flushMusixmatchToken(List<String> tokens, List<Long> starts,
                                             StringBuilder token, long start) {
        String value = token.toString().trim();
        if (!value.isEmpty() && start >= 0L) {
            tokens.add(value);
            starts.add(start);
        }
        token.setLength(0);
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
        return spreadPlainLyrics(text, 0L, source);
    }

    /**
     * Port of LyricsZymu's LyricsFetcher.spread(): plain-text lyrics receive
     * estimated line timestamps so the existing synchronized lyric view can
     * advance through them at a useful pace without claiming word sync.
     */
    private static LyricsDocument spreadPlainLyrics(String text, long durationMs, String source) {
        if (text == null || text.isBlank()) return new LyricsDocument(List.of(), source, false);
        List<String> content = new ArrayList<>();
        for (String raw : text.replace("\r", "").split("\n")) {
            String line = raw.trim();
            if (!line.isEmpty() && !line.startsWith("[")) content.add(line);
        }
        if (content.isEmpty()) return new LyricsDocument(List.of(), source, false);

        long startMs = 9_000L;
        long endMs = durationMs > 30_000L
                ? Math.max(startMs, durationMs - 6_000L)
                : startMs + content.size() * 3_600L;
        double interval = Math.max(1_800.0, (double) (endMs - startMs) / content.size());
        List<LyricLine> lines = new ArrayList<>(content.size());
        for (int i = 0; i < content.size(); i++) {
            long timestamp = startMs + (long) (i * interval);
            lines.add(new LyricLine(timestamp, content.get(i)));
        }
        return new LyricsDocument(lines, source, false);
    }

    private boolean isCurrent(long token) {
        return !closed && requestSequence.get() == token && !Thread.currentThread().isInterrupted();
    }

    private synchronized void publish(long token, LyricsLookupResult result) {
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

    private static boolean matchesTrackMetadata(LyricsTrack track, String title,
                                                 String artist, long durationSeconds) {
        if (titleMatchScore(track.title(), title) >= 1000.0) return false;
        if (!track.artist().isBlank() && !similarArtist(track.artist(), artist)) return false;
        long candidateDurationMs = durationSeconds > 0L && durationSeconds <= MAX_DURATION_MS / 1000L
                ? durationSeconds * 1000L : 0L;
        return track.durationMs() <= 0L || candidateDurationMs <= 0L
                || Math.abs(track.durationMs() - candidateDurationMs) <= 3_000L;
    }

    private static boolean similar(String expected, String actual) {
        return titleMatchScore(expected, actual) < 1000.0;
    }

    private static boolean similarArtist(String expected, String actual) {
        String a = normalize(canonicalArtist(expected)).replace(" ", "");
        String b = normalize(canonicalArtist(actual)).replace(" ", "");
        if (a.isEmpty() || b.isEmpty()) return false;
        return a.equals(b) || (Math.min(a.length(), b.length()) >= 4
                && (a.contains(b) || b.contains(a)));
    }

    private static double titleMatchScore(String expected, String actual) {
        String a = normalize(canonicalTitle(expected)).replace(" ", "");
        String b = normalize(canonicalTitle(actual)).replace(" ", "");
        if (a.isEmpty() || b.isEmpty()) return 1000.0;
        if (a.equals(b)) return 0.0;
        if (Math.min(a.length(), b.length()) >= 4 && (a.contains(b) || b.contains(a))) {
            return 0.18 + (double) Math.abs(a.length() - b.length()) / Math.max(a.length(), b.length());
        }
        int distance = editDistance(a, b);
        double ratio = 1.0 - (double) distance / Math.max(a.length(), b.length());
        return ratio >= 0.82 ? 0.55 + (1.0 - ratio) : 1000.0;
    }

    private static int editDistance(String left, String right) {
        int[] previous = new int[right.length() + 1];
        int[] current = new int[right.length() + 1];
        for (int j = 0; j <= right.length(); j++) previous[j] = j;
        for (int i = 1; i <= left.length(); i++) {
            current[0] = i;
            for (int j = 1; j <= right.length(); j++) {
                int cost = left.charAt(i - 1) == right.charAt(j - 1) ? 0 : 1;
                current[j] = Math.min(Math.min(current[j - 1] + 1, previous[j] + 1),
                        previous[j - 1] + cost);
            }
            int[] swap = previous;
            previous = current;
            current = swap;
        }
        return previous[right.length()];
    }

    private static String canonicalTitle(String value) {
        if (value == null) return "";
        return value.toLowerCase(Locale.ROOT)
                .replaceAll("(?i)\\s*\\((?:[^)]*(?:sped\\s*up|speed\\s*up|slowed|reverb|nightcore|daycore|remix|rmx|bootleg|mashup|vip mix)[^)]*)\\)", " ")
                .replaceAll("(?i)\\s*\\[(?:[^]]*(?:sped\\s*up|speed\\s*up|slowed|reverb|nightcore|daycore|remix|rmx|bootleg|mashup|vip mix)[^]]*)\\]", " ")
                .replaceAll("(?i)\\b(sped\\s*up|speed\\s*up|slowed(?:\\s*down)?|reverb|nightcore|daycore|remix|rmx|bootleg|mashup|vip mix)\\b", " ")
                .replaceAll("[\\s\\-–—|]+$", "").replaceAll("\\s+", " ").trim();
    }

    private static String canonicalArtist(String value) {
        if (value == null) return "";
        return value.replaceAll("(?i)\\s+(feat(?:uring)?|ft\\.?|with)\\s+.*$", "").trim();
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
    public synchronized void close() {
        if (closed) return;
        closed = true;
        requestSequence.incrementAndGet();
        worker.shutdownNow();
    }
}
