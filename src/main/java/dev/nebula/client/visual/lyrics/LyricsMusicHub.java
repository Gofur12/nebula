package dev.nebula.client.visual.lyrics;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** First-party catalog search for the in-client music hub. Playback is handled separately. */
public final class LyricsMusicHub {
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "Nebula-MusicHub");
        thread.setDaemon(true);
        return thread;
    });
    private static volatile List<CatalogTrack> youtubeResults = List.of();
    private static volatile String status = "";
    private static volatile boolean searching;
    private static volatile boolean loadingMore;
    private static volatile boolean hasMore;
    private static volatile String continuationToken = "";
    private static volatile String activeQuery = "";
    private static String pendingQuery = "";
    // LyricsZymu NativeMusicHub parity: five-minute, access-ordered, bounded search cache.
    private static final long SEARCH_CACHE_TTL_MS = 300_000L;
    private static final int SEARCH_CACHE_MAX_ENTRIES = 24;
    private static final Map<String, CachedYoutubeSearch> SEARCH_CACHE =
            new LinkedHashMap<>(32, 0.75f, true);

    private static final String[] STRICT_ALT_KEYWORDS = {
            "dj", "remix", "rmx", "flip", "remake", "re make", "extended", "live", "cover", "mashup",
            "bootleg", "rework", "vip", "edit", "nightcore", "slowed", "sped up", "speed up",
            "acoustic", "akustik", "karaoke", "minus one", "16-bit", "16 bit", "16bit",
            "instrumental", "instrumen", "8d", "reverb", "bass boosted", "tribute", "ringtone", "loop"
    };
    private static final java.util.regex.Pattern LONG_OR_INSTRUMENTAL_QUERY = java.util.regex.Pattern.compile(
            "(?i)(instrumen|instrumental|bgm|backsound|back\\s*sound|relax|study|sleep|meditat|lofi|lo-fi|ambient|soundtrack|\\bost\\b|orchestra|piano|guitar|violin|sax|cello|flute|gamelan|angklung|acoustic|classical|jazz|cafe|rain|white\\s*noise|nature|healing|yoga|focus|nonstop|compilation|medley|karaoke|minus\\s*one|\\bhour\\b|\\bhours\\b|\\bjam\\b|extended|\\b\\d+\\s*(h|hr|hrs|hour|hours|j|jam|menit)\\b)"
    );

    private LyricsMusicHub() { }

    public static synchronized void searchYoutube(String query) {
        String clean = query == null ? "" : query.trim();
        if (clean.length() > 160) clean = clean.substring(0, 160).trim();
        if (clean.isEmpty()) {
            youtubeResults = List.of();
            continuationToken = "";
            activeQuery = "";
            hasMore = false;
            loadingMore = false;
            if (searching) {
                // A null pending query is an explicit clear request, distinct from no pending request.
                pendingQuery = null;
                status = "Search cleared…";
            } else {
                pendingQuery = "";
                status = "Enter a song or artist to search";
            }
            return;
        }
        youtubeResults = List.of();
        continuationToken = "";
        hasMore = false;
        activeQuery = clean;
        if (searching) {
            // Keep only the newest request and hide results from the older in-flight query.
            pendingQuery = clean;
            status = "Search queued…";
            return;
        }
        searching = true;
        status = "Searching YouTube Music…";
        final String searchQuery = clean;
        WORKER.execute(() -> runSearches(searchQuery));
    }

    private static void runSearches(String firstQuery) {
        
        String query = firstQuery;
        while (!query.isBlank()) {
            List<CatalogTrack> parsed = List.of();
            String nextToken = "";
            String resultStatus;
            CachedYoutubeSearch cached = getCachedSearch(query);
            if (cached != null) {
                parsed = cached.tracks();
                nextToken = cached.continuationToken();
                resultStatus = parsed.size() + " results · cached YouTube catalog";
            } else try {
                JsonObject client = new JsonObject();
                client.addProperty("clientName", "WEB_REMIX");
                client.addProperty("clientVersion", "1.20240101.01.00");
                JsonObject context = new JsonObject();
                context.add("client", client);
                JsonObject body = new JsonObject();
                body.add("context", context);
                body.addProperty("query", query);
                body.addProperty("params", "EgWKAQIIAWoMEAMQBBAJEAoQBRAV");
                String response = postSearch(body.toString());
                parsed = List.copyOf(parseYoutubeMusic(response));
                nextToken = extractContinuationToken(response);
                parsed = rankCatalogResults(query, filterCatalogResults(query, parsed));
                if (parsed.isEmpty()) {
                    JsonObject webClient = new JsonObject();
                    webClient.addProperty("clientName", "WEB");
                    webClient.addProperty("clientVersion", "2.20240501.01.00");
                    JsonObject webContext = new JsonObject();
                    webContext.add("client", webClient);
                    JsonObject webBody = new JsonObject();
                    webBody.add("context", webContext);
                    webBody.addProperty("query", query);
                    webBody.addProperty("params", "EgIQAQ==");
                    String webResponse = postSearch(webBody.toString(),
                            "https://www.youtube.com/youtubei/v1/search?prettyPrint=false",
                            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36",
                            "https://www.youtube.com");
                    parsed = List.copyOf(parseYoutubeWeb(webResponse, maxYoutubeDurationMs(query)));
                    nextToken = extractContinuationToken(webResponse);
                    parsed = rankCatalogResults(query, filterCatalogResults(query, parsed));
                }
                if (parsed.isEmpty()) {
                    JsonObject androidClient = new JsonObject();
                    androidClient.addProperty("clientName", "ANDROID");
                    androidClient.addProperty("clientVersion", "19.29.37");
                    JsonObject androidContext = new JsonObject();
                    androidContext.add("client", androidClient);
                    JsonObject androidBody = new JsonObject();
                    androidBody.add("context", androidContext);
                    androidBody.addProperty("query", query);
                    androidBody.addProperty("params", "EgIQAQ==");
                    String androidResponse = postSearch(androidBody.toString(),
                            "https://www.youtube.com/youtubei/v1/search?prettyPrint=false",
                            "com.google.android.youtube/19.29.37 (Linux; U; Android 13) gzip",
                            "https://www.youtube.com");
                    parsed = List.copyOf(parseYoutubeWeb(androidResponse, maxYoutubeDurationMs(query)));
                    nextToken = extractContinuationToken(androidResponse);
                    parsed = rankCatalogResults(query, filterCatalogResults(query, parsed));
                }
                resultStatus = parsed.isEmpty() ? "No YouTube Music results"
                        : parsed.size() + " results · YouTube catalog";
                if (!parsed.isEmpty()) putCachedSearch(query, parsed, nextToken);
            } catch (Exception error) {
                resultStatus = "YouTube Music search failed: " + safeMessage(error);
            }

            synchronized (LyricsMusicHub.class) {
                String newestQuery = pendingQuery;
                pendingQuery = "";
                if (newestQuery == null) {
                    youtubeResults = List.of();
                    status = "Search cleared";
                    searching = false;
                    return;
                }
                if (newestQuery.isBlank()) {
                    youtubeResults = parsed;
                    continuationToken = nextToken;
                    hasMore = !nextToken.isBlank() && parsed.size() < 100;
                    activeQuery = query;
                    status = resultStatus;
                    searching = false;
                    return;
                }
                query = newestQuery;
                status = "Searching latest query…";
            }
        }
        synchronized (LyricsMusicHub.class) {
            searching = false;
        }
    }

    private static String postSearch(String json) throws Exception {
        return postSearch(json, "https://music.youtube.com/youtubei/v1/search?prettyPrint=false",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/124.0.0.0 Safari/537.36",
                "https://music.youtube.com");
    }

    private static String postSearch(String json, String endpoint, String userAgent, String origin) throws Exception {
        Exception lastFailure = null;
        for (int attempt = 0; attempt < 2; attempt++) {
            HttpURLConnection connection = null;
            try {
                connection = (HttpURLConnection) new URL(endpoint).openConnection();
                connection.setConnectTimeout(8000);
                connection.setReadTimeout(15000);
                connection.setRequestMethod("POST");
                connection.setDoOutput(true);
                connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                connection.setRequestProperty("Accept", "*/*");
                connection.setRequestProperty("Origin", origin);
                connection.setRequestProperty("Referer", origin + "/");
                connection.setRequestProperty("User-Agent", userAgent);
                try (OutputStream output = connection.getOutputStream()) {
                    output.write(json.getBytes(StandardCharsets.UTF_8));
                }
                int code = connection.getResponseCode();
                if (code < 200 || code >= 300) {
                    InputStream error = connection.getErrorStream();
                    String detail = error == null ? "" : readLimited(error, 512_000);
                    IllegalStateException failure = new IllegalStateException(
                            "YouTube Music returned HTTP " + code + ": " + detail);
                    if (attempt == 0 && isRetryableHttpCode(code)) {
                        lastFailure = failure;
                    } else {
                        throw failure;
                    }
                } else {
                    try (InputStream input = connection.getInputStream()) {
                        return readLimited(input, 2_500_000);
                    }
                }
            } catch (IOException failure) {
                if (attempt != 0) throw failure;
                lastFailure = failure;
            } finally {
                if (connection != null) connection.disconnect();
            }
            try {
                Thread.sleep(350L);
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                throw interrupted;
            }
        }
        if (lastFailure != null) throw lastFailure;
        throw new IOException("YouTube Music request failed");
    }

    private static boolean isRetryableHttpCode(int code) {
        return code == 429 || code == 500 || code == 502 || code == 503 || code == 504;
    }

    private static String readLimited(InputStream input, int limit) throws Exception {
        try (InputStream in = input; java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int total = 0, count;
            while ((count = in.read(buffer)) != -1) {
                if (count > limit - total)
                    throw new IOException("YouTube Music response exceeds " + limit + " bytes");
                out.write(buffer, 0, count);
                total += count;
            }
            return out.toString(StandardCharsets.UTF_8);
        }
    }

    public static List<CatalogTrack> youtubeResults() { return youtubeResults; }
    public static String status() { return status; }
    public static boolean searching() { return searching; }
    public static boolean loadingMore() { return loadingMore; }
    public static boolean hasMore() { return hasMore; }

    /** Loads the next YouTube Music continuation batch, matching LyricsZymu's loadMore flow. */
    public static synchronized void loadMoreYoutube() {
        if (searching || loadingMore || !hasMore || continuationToken.isBlank()
                || youtubeResults.size() >= 100) return;
        loadingMore = true;
        String token = continuationToken;
        String query = activeQuery;
        status = "Loading more YouTube Music results…";
        WORKER.execute(() -> {
            List<CatalogTrack> next = List.of();
            String nextToken = "";
            String failure = "";
            try {
                JsonObject client = new JsonObject();
                client.addProperty("clientName", "WEB_REMIX");
                client.addProperty("clientVersion", "1.20240101.01.00");
                JsonObject context = new JsonObject();
                context.add("client", client);
                JsonObject body = new JsonObject();
                body.add("context", context);
                body.addProperty("continuation", token);
                String response = postSearch(body.toString());
                next = rankCatalogResults(query, filterCatalogResults(query, parseYoutubeMusic(response)));
                nextToken = extractContinuationToken(response);
                if (next.isEmpty()) {
                    JsonObject webClient = new JsonObject();
                    webClient.addProperty("clientName", "WEB");
                    webClient.addProperty("clientVersion", "2.20240501.01.00");
                    JsonObject webContext = new JsonObject();
                    webContext.add("client", webClient);
                    JsonObject webBody = new JsonObject();
                    webBody.add("context", webContext);
                    webBody.addProperty("continuation", token);
                    String webResponse = postSearch(webBody.toString(),
                            "https://www.youtube.com/youtubei/v1/search?prettyPrint=false",
                            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36",
                            "https://www.youtube.com");
                    next = rankCatalogResults(query, filterCatalogResults(query, parseYoutubeWeb(webResponse, maxYoutubeDurationMs(query))));
                    nextToken = extractContinuationToken(webResponse);
                }
            } catch (Exception error) {
                failure = safeMessage(error);
            }
            synchronized (LyricsMusicHub.class) {
                if (!activeQuery.equals(query)) {
                    loadingMore = false;
                    return;
                }
                LinkedHashSet<String> seen = new LinkedHashSet<>();
                for (CatalogTrack item : youtubeResults) seen.add(item.videoId());
                ArrayList<CatalogTrack> merged = new ArrayList<>(youtubeResults);
                for (CatalogTrack item : next) {
                    if (merged.size() >= 100) break;
                    if (seen.add(item.videoId())) merged.add(item);
                }
                youtubeResults = Collections.unmodifiableList(merged);
                continuationToken = nextToken;
                hasMore = !nextToken.isBlank() && merged.size() < 100;
                if (!merged.isEmpty()) putCachedSearch(query, merged, nextToken);
                loadingMore = false;
                if (!failure.isBlank()) status = "Load more failed: " + failure;
                else if (merged.size() == 0) status = "No additional YouTube Music results";
                else status = "Showing " + merged.size() + " results · YouTube catalog";
            }
        });
    }

    /** Ported from LyricsZymu NativeMusicHub: reject unrequested alternate versions. */
    private static List<CatalogTrack> filterCatalogResults(String query, List<CatalogTrack> input) {
        if (input == null || input.isEmpty()) return List.of();
        long maxDuration = LONG_OR_INSTRUMENTAL_QUERY.matcher(query == null ? "" : query).find()
                ? 14_400_000L : 900_000L;
        ArrayList<CatalogTrack> accepted = new ArrayList<>(input.size());
        for (CatalogTrack track : input) {
            if (track == null || track.title().isBlank()) continue;
            if (track.durationMs() > 0L
                    && (track.durationMs() < 30_000L || track.durationMs() > maxDuration)) continue;
            if (hasUnrequestedAlternate(query, track.title(), track.artist())) continue;
            accepted.add(track);
        }
        return List.copyOf(accepted);
    }

    private static boolean hasUnrequestedAlternate(String query, String title, String artist) {
        String wanted = normalizeKeywordText(query);
        String candidateTitle = normalizeKeywordText(title);
        String candidateArtist = normalizeKeywordText(artist);
        for (String keyword : STRICT_ALT_KEYWORDS) {
            boolean inTitle = containsKeywordToken(candidateTitle, keyword);
            boolean inArtist = !keyword.equals("live") && !keyword.equals("cover")
                    && !keyword.equals("dj") && containsKeywordToken(candidateArtist, keyword);
            if ((inTitle || inArtist) && !matchesKeywordFamily(wanted, keyword)) return true;
        }
        return false;
    }

    private static boolean matchesKeywordFamily(String query, String keyword) {
        return switch (keyword) {
            case "remix", "rmx" -> containsKeywordToken(query, "remix") || containsKeywordToken(query, "rmx");
            case "sped up", "speed up" -> containsKeywordToken(query, "sped up") || containsKeywordToken(query, "speed up");
            case "remake", "re make" -> containsKeywordToken(query, "remake") || containsKeywordToken(query, "re make");
            case "acoustic", "akustik" -> containsKeywordToken(query, "acoustic") || containsKeywordToken(query, "akustik");
            case "16-bit", "16 bit", "16bit" -> containsKeywordToken(query, "16-bit")
                    || containsKeywordToken(query, "16 bit") || containsKeywordToken(query, "16bit");
            case "instrumental", "instrumen" -> containsKeywordToken(query, "instrumental")
                    || containsKeywordToken(query, "instrumen");
            default -> containsKeywordToken(query, keyword);
        };
    }

    /** Port of LyricsZymu NativeMusicHub.scoreMatch/tokenOverlap for stable relevance ranking. */
    private static List<CatalogTrack> rankCatalogResults(String query, List<CatalogTrack> input) {
        if (input == null || input.size() < 2) return input == null ? List.of() : input;
        ArrayList<CatalogTrack> ranked = new ArrayList<>(input);
        ranked.sort((left, right) -> Integer.compare(
                catalogMatchScore(query, right), catalogMatchScore(query, left)));
        return List.copyOf(ranked);
    }

    private static int catalogMatchScore(String query, CatalogTrack track) {
        String wanted = normalizeWords(query);
        String title = normalizeWords(track.title());
        String artist = normalizeWords(track.artist());
        if (title.isEmpty()) return -100;
        int score;
        if (title.equals(wanted)) score = 60;
        else if (title.contains(wanted) || wanted.contains(title)) score = 40;
        else {
            int overlap = tokenOverlap(wanted, title);
            score = overlap == 0 ? -50 : overlap * 18;
        }
        if (!artist.isEmpty()) score += Math.min(24, tokenOverlap(wanted, artist) * 8);
        String requested = normalizeKeywordText(query);
        String candidate = normalizeKeywordText(track.title());
        for (String alternate : new String[]{"tribute", "ringtone", "8d", "432hz", "mashup",
                "bootleg", "rework", "reverb", "bass boosted", "edit", "vip", "loop", "minus one"}) {
            if (containsKeywordToken(candidate, alternate)
                    && !containsKeywordToken(requested, alternate)) score -= 180;
        }
        return score;
    }

    private static String normalizeWords(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT)
                .replaceAll("\\([^)]*(feat|ft|remaster|official|audio|video|lyrics)[^)]*\\)", " ")
                .replaceAll("[^a-z0-9\\s]", " ").replaceAll("\\s+", " ").trim();
    }

    private static int tokenOverlap(String left, String right) {
        if (left.isEmpty() || right.isEmpty()) return 0;
        java.util.HashSet<String> rightTokens = new java.util.HashSet<>(List.of(right.split("\\s+")));
        int matches = 0;
        for (String token : left.split("\\s+")) {
            if (token.length() >= 2 && rightTokens.contains(token)) matches++;
        }
        return matches;
    }

    private static long maxYoutubeDurationMs(String query) {
        return LONG_OR_INSTRUMENTAL_QUERY.matcher(query == null ? "" : query).find()
                ? 14_400_000L : 900_000L;
    }

    private static String normalizeKeywordText(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT)
                .replaceAll("[-_/]+", " ").replaceAll("\\s+", " ").trim();
    }

    private static boolean containsKeywordToken(String value, String keyword) {
        if (value == null || value.isEmpty() || keyword == null || keyword.isEmpty()) return false;
        String haystack = " " + value + " ";
        String needle = " " + normalizeKeywordText(keyword) + " ";
        return haystack.contains(needle);
    }

    private static synchronized CachedYoutubeSearch getCachedSearch(String query) {
        String key = normalizeCacheKey(query);
        CachedYoutubeSearch cached = SEARCH_CACHE.get(key);
        if (cached == null) return null;
        if (System.currentTimeMillis() - cached.cachedAtMs() > SEARCH_CACHE_TTL_MS) {
            SEARCH_CACHE.remove(key);
            return null;
        }
        return cached;
    }

    private static synchronized void putCachedSearch(String query, List<CatalogTrack> tracks,
                                                       String token) {
        if (tracks == null || tracks.isEmpty()) return;
        SEARCH_CACHE.put(normalizeCacheKey(query), new CachedYoutubeSearch(
                List.copyOf(tracks), token == null ? "" : token, System.currentTimeMillis()));
        while (SEARCH_CACHE.size() > SEARCH_CACHE_MAX_ENTRIES) {
            String eldest = SEARCH_CACHE.keySet().iterator().next();
            SEARCH_CACHE.remove(eldest);
        }
    }

    private static String normalizeCacheKey(String query) {
        return query == null ? "" : query.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    }

    private record CachedYoutubeSearch(List<CatalogTrack> tracks, String continuationToken,
                                       long cachedAtMs) { }

    private static String extractContinuationToken(String json) {
        if (json == null || json.isBlank()) return "";
        try { return findContinuation(JsonParser.parseString(json), 0); }
        catch (RuntimeException ignored) { return ""; }
    }

    private static String findContinuation(JsonElement element, int depth) {
        if (element == null || depth > 56) return "";
        if (element.isJsonObject()) {
            JsonObject object = element.getAsJsonObject();
            JsonElement command = object.get("continuationCommand");
            if (command != null && command.isJsonObject()) {
                String token = findString(command, "token");
                if (!token.isBlank()) return token;
            }
            for (String key : List.of("nextContinuationData", "reloadContinuationData")) {
                JsonElement data = object.get(key);
                if (data != null && data.isJsonObject()) {
                    String token = findString(data, "continuation");
                    if (!token.isBlank()) return token;
                }
            }
            for (var entry : object.entrySet()) {
                String found = findContinuation(entry.getValue(), depth + 1);
                if (!found.isBlank()) return found;
            }
        } else if (element.isJsonArray()) {
            for (JsonElement child : element.getAsJsonArray()) {
                String found = findContinuation(child, depth + 1);
                if (!found.isBlank()) return found;
            }
        }
        return "";
    }

    static List<CatalogTrack> parseYoutubeMusic(String json) {
        if (json == null || json.isBlank()) return List.of();
        JsonElement root = JsonParser.parseString(json);
        ArrayList<JsonObject> renderers = new ArrayList<>();
        collectMusicRenderers(root, renderers, 0);
        ArrayList<CatalogTrack> results = new ArrayList<>();
        LinkedHashSet<String> seen = new LinkedHashSet<>();
        for (JsonObject item : renderers) {
            String videoId = findString(item, "videoId");
            if (!videoId.matches("[A-Za-z0-9_-]{11}") || !seen.add(videoId)) continue;
            JsonArray columns = item.has("flexColumns") && item.get("flexColumns").isJsonArray()
                    ? item.getAsJsonArray("flexColumns") : null;
            if (columns == null || columns.isEmpty()) continue;
            String title = textFrom(columns.get(0));
            String subtitle = columns.size() > 1 ? textFrom(columns.get(1)) : "";
            String artist = "";
            String album = "";
            long duration = 0L;
            for (String part : subtitle.split("\\s*•\\s*")) {
                String value = part.trim();
                long parsed = parseDuration(value);
                if (parsed > 0L) duration = parsed;
                else if (!value.isBlank() && !value.equalsIgnoreCase("Song") && !value.equalsIgnoreCase("Video")) {
                    if (artist.isBlank()) artist = value;
                    else if (album.isBlank()) album = value;
                }
            }
            if (title.isBlank()) continue;
            String thumbnail = findThumbnail(item);
            results.add(new CatalogTrack(videoId, title, artist, album, duration, thumbnail,
                    "https://music.youtube.com/watch?v=" + videoId, "YouTube Music"));
            if (results.size() >= 50) break;
        }
        return Collections.unmodifiableList(results);
    }


    /** Port of LyricsZymu's WEB/ANDROID fallback parser. */
    static List<CatalogTrack> parseYoutubeWeb(String json) {
        return parseYoutubeWeb(json, 900_000L);
    }

    /** LyricsZymu's query-aware duration window for WEB/ANDROID fallback results. */
    static List<CatalogTrack> parseYoutubeWeb(String json, long maxDurationMs) {
        if (json == null || json.isBlank()) return List.of();
        long durationLimit = maxDurationMs > 0L ? maxDurationMs : 900_000L;
        ArrayList<JsonObject> renderers = new ArrayList<>();
        try { collectVideoRenderers(JsonParser.parseString(json), renderers, 0); }
        catch (RuntimeException ignored) { return List.of(); }
        ArrayList<CatalogTrack> results = new ArrayList<>();
        LinkedHashSet<String> seen = new LinkedHashSet<>();
        for (JsonObject item : renderers) {
            String id = findString(item, "videoId");
            if (!id.matches("[A-Za-z0-9_-]{11}") || !seen.add(id) || isShortsOrLive(item)) continue;
            String title = readRunsOrSimpleText(item.get("title"));
            if (title.isBlank()) title = readRunsOrSimpleText(item.get("headline"));
            title = title.replaceFirst("^\\(\\d+\\)\\s*", "")
                    .replaceAll("(?i)\\s*[-–—|]\\s*youtube(\\s*music)?\\s*$", "").trim();
            if (title.isBlank()) continue;
            String artist = readRunsOrSimpleText(item.get("ownerText"));
            if (artist.isBlank()) artist = readRunsOrSimpleText(item.get("longBylineText"));
            if (artist.isBlank()) artist = readRunsOrSimpleText(item.get("shortBylineText"));
            artist = artist.replaceAll("(?i)\\s*-\\s*topic$", "").trim();
            long duration = parseDuration(readRunsOrSimpleText(item.get("lengthText")));
            if (duration > 0L && (duration < 30_000L || duration > durationLimit)) continue;
            String thumbnail = "";
            JsonElement thumb = item.get("thumbnail");
            if (thumb != null && thumb.isJsonObject()) {
                JsonElement thumbs = thumb.getAsJsonObject().get("thumbnails");
                if (thumbs != null && thumbs.isJsonArray() && !thumbs.getAsJsonArray().isEmpty()) {
                    JsonElement last = thumbs.getAsJsonArray().get(thumbs.getAsJsonArray().size() - 1);
                    if (last.isJsonObject()) thumbnail = findString(last, "url");
                }
            }
            if (thumbnail.isBlank()) thumbnail = "https://i.ytimg.com/vi/" + id + "/mqdefault.jpg";
            results.add(new CatalogTrack(id, title, artist.isBlank() ? "YouTube" : artist, "",
                    duration, thumbnail, "https://www.youtube.com/watch?v=" + id, "YouTube"));
            if (results.size() >= 50) break;
        }
        return Collections.unmodifiableList(results);
    }

    private static void collectVideoRenderers(JsonElement element, List<JsonObject> out, int depth) {
        if (element == null || depth > 48 || out.size() >= 100) return;
        if (element.isJsonObject()) {
            JsonObject object = element.getAsJsonObject();
            for (String key : List.of("videoRenderer", "compactVideoRenderer", "videoWithContextRenderer")) {
                if (object.has(key) && object.get(key).isJsonObject()) out.add(object.getAsJsonObject(key));
            }
            for (var entry : object.entrySet()) collectVideoRenderers(entry.getValue(), out, depth + 1);
        } else if (element.isJsonArray()) {
            for (JsonElement child : element.getAsJsonArray()) collectVideoRenderers(child, out, depth + 1);
        }
    }

    private static String readRunsOrSimpleText(JsonElement element) {
        if (element == null || !element.isJsonObject()) return "";
        JsonObject object = element.getAsJsonObject();
        String simple = findString(object, "simpleText");
        if (!simple.isBlank()) return simple.trim();
        JsonElement runs = object.get("runs");
        if (runs == null || !runs.isJsonArray()) return "";
        StringBuilder text = new StringBuilder();
        for (JsonElement run : runs.getAsJsonArray()) {
            if (run.isJsonObject()) text.append(findString(run, "text"));
        }
        return text.toString().trim();
    }

    private static boolean isShortsOrLive(JsonObject item) {
        JsonElement endpoint = item.get("navigationEndpoint");
        if (endpoint != null && endpoint.isJsonObject()) {
            JsonObject nav = endpoint.getAsJsonObject();
            if (nav.has("reelWatchEndpoint") || findString(nav, "url").contains("/shorts/")) return true;
        }
        if (!item.has("lengthText")) return true;
        JsonElement badges = item.get("badges");
        if (badges != null && badges.isJsonArray()) {
            for (JsonElement badge : badges.getAsJsonArray()) {
                String style = findString(badge, "style").toUpperCase(Locale.ROOT);
                String label = findString(badge, "label").toUpperCase(Locale.ROOT);
                if (style.contains("LIVE") || label.equals("LIVE") || label.contains("SHORTS")) return true;
            }
        }
        return false;
    }

    private static void collectMusicRenderers(JsonElement element, List<JsonObject> out, int depth) {
        if (element == null || depth > 48 || out.size() >= 100) return;
        if (element.isJsonObject()) {
            JsonObject object = element.getAsJsonObject();
            if (object.has("flexColumns") && object.get("flexColumns").isJsonArray())
                out.add(object);
            for (var entry : object.entrySet()) collectMusicRenderers(entry.getValue(), out, depth + 1);
        } else if (element.isJsonArray()) {
            for (JsonElement child : element.getAsJsonArray()) collectMusicRenderers(child, out, depth + 1);
        }
    }

    private static String textFrom(JsonElement element) {
        if (element == null || element.isJsonNull()) return "";
        if (element.isJsonPrimitive()) return element.getAsString();
        if (element.isJsonArray()) {
            StringBuilder result = new StringBuilder();
            for (JsonElement child : element.getAsJsonArray()) {
                String value = textFrom(child);
                if (!value.isBlank()) { if (!result.isEmpty()) result.append(' '); result.append(value); }
            }
            return result.toString().trim();
        }
        if (element.isJsonObject()) {
            JsonObject object = element.getAsJsonObject();
            if (object.has("text") && object.get("text").isJsonPrimitive()) return object.get("text").getAsString();
            if (object.has("simpleText")) return textFrom(object.get("simpleText"));
            if (object.has("runs")) return textFrom(object.get("runs"));
            if (object.has("flexColumnRenderer")) return textFrom(object.get("flexColumnRenderer"));
            if (object.has("text")) return textFrom(object.get("text"));
        }
        return "";
    }

    private static String findString(JsonElement element, String key) {
        if (element == null || element.isJsonNull()) return "";
        if (element.isJsonObject()) {
            JsonObject object = element.getAsJsonObject();
            if (object.has(key) && object.get(key).isJsonPrimitive()) return object.get(key).getAsString();
            for (var entry : object.entrySet()) {
                String found = findString(entry.getValue(), key);
                if (!found.isBlank()) return found;
            }
        } else if (element.isJsonArray()) {
            for (JsonElement child : element.getAsJsonArray()) {
                String found = findString(child, key);
                if (!found.isBlank()) return found;
            }
        }
        return "";
    }

    private static String findThumbnail(JsonObject item) {
        String direct = findString(item, "url");
        try {
            java.net.URI uri = java.net.URI.create(direct);
            String host = uri.getHost();
            if ("https".equalsIgnoreCase(uri.getScheme()) && host != null
                    && (host.equalsIgnoreCase("ytimg.com") || host.toLowerCase(Locale.ROOT).endsWith(".ytimg.com")
                    || host.equalsIgnoreCase("googleusercontent.com")
                    || host.toLowerCase(Locale.ROOT).endsWith(".googleusercontent.com"))) {
                return uri.toString();
            }
        } catch (IllegalArgumentException ignored) { }
        String id = findString(item, "videoId");
        return id.matches("[A-Za-z0-9_-]{11}")
                ? "https://i.ytimg.com/vi/" + id + "/mqdefault.jpg" : "";
    }

    private static long parseDuration(String value) {
        if (value == null || !value.matches("\\d{1,2}:\\d{2}(:\\d{2})?")) return 0L;
        String[] parts = value.split(":");
        try {
            long first = Long.parseLong(parts[0]);
            long second = Long.parseLong(parts[1]);
            long last = parts.length == 3 ? Long.parseLong(parts[2]) : second;
            if (last >= 60L || (parts.length == 3 && second >= 60L)) return 0L;
            long totalSeconds = parts.length == 3
                    ? Math.addExact(Math.multiplyExact(first, 3600L),
                            Math.addExact(Math.multiplyExact(second, 60L), last))
                    : Math.addExact(Math.multiplyExact(first, 60L), last);
            return Math.multiplyExact(totalSeconds, 1000L);
        } catch (NumberFormatException | ArithmeticException ignored) {
            return 0L;
        }
    }

    private static String safeMessage(Exception error) {
        String message = error.getMessage();
        if (message == null || message.isBlank()) return error.getClass().getSimpleName();
        return message.length() > 90 ? message.substring(0, 90) : message;
    }

    public record CatalogTrack(String videoId, String title, String artist, String album, long durationMs,
                               String thumbnailUrl, String pageUrl, String provider) {
        public CatalogTrack {
            videoId = clean(videoId); title = clean(title); artist = clean(artist); album = clean(album);
            thumbnailUrl = clean(thumbnailUrl); pageUrl = clean(pageUrl); provider = clean(provider);
        }
        private static String clean(String value) { return value == null ? "" : value.trim(); }
        public String durationLabel() {
            if (durationMs <= 0L) return "Live / unknown length";
            long seconds = durationMs / 1000L;
            return String.format(Locale.ROOT, "%d:%02d", seconds / 60L, seconds % 60L);
        }
    }
}