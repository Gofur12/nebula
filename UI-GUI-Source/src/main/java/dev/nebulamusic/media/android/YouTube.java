package dev.nebulamusicmusic.media.android;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.nebulamusicmusic.media.lyscraft.Track;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Talks to YouTube directly from Java. It only ever fetches the video id it is given:
 * there is no fallback to another site or another upload of the song.
 */
public final class YouTube {
   /** A player identity. Versions go stale; when streams stop working, update these from yt-dlp's INNERTUBE_CLIENTS. */
   private record Client(String name, int id, String version, String userAgent, Map<String, String> extra) {
   }

   private static final Client VISIONOS = new Client("VISIONOS", 101, "1.02",
      "Mozilla/5.0 (Macintosh; Intel Mac OS X 15_7_3) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/18.0 Safari/605.1.15",
      Map.of("deviceMake", "Apple", "deviceModel", "RealityDevice17,1", "osName", "visionOS", "osVersion", "26.5.23O471"));
   /** Second choice: still serves the combined 360p file (itag 18) without a token. */
   private static final Client ANDROID_VR = new Client("ANDROID_VR", 28, "1.65.10",
      "com.google.android.apps.youtube.vr.oculus/1.65.10 (Linux; U; Android 12L; eureka-user Build/SQ3A.220605.009.A1) gzip",
      Map.of("deviceMake", "Oculus", "deviceModel", "Quest 3", "osName", "Android", "osVersion", "12L"));
   private static final Client WEB = new Client("WEB", 1, "2.20250312.04.00",
      "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36", Map.of());

   private static final String API = "https://www.youtube.com/youtubei/v1/";
   private static final int CHUNK = 1 << 20;
   private static final long MAX_BYTES = 200L << 20;
   private static volatile String visitorData = "";

   private YouTube() {
   }

   // ---------------------------------------------------------------- YouTube Music

   private static final Client MUSIC = new Client("WEB_REMIX", 67, "1.20250310.01.00", WEB.userAgent(), Map.of());
   private static final String MUSIC_API = "https://music.youtube.com/youtubei/v1/";

   /** A song from the YouTube Music catalogue, with its square album art. */
   public record Song(String id, String title, String artist, String album, int seconds, String art) {
   }

   /** Songs only (no videos or hour-long compilations). */
   public static List<Song> searchMusic(String query, int count) throws IOException {
      JsonObject body = new JsonObject();
      body.addProperty("query", query);
      body.addProperty("params", "EgWKAQIIAWoKEAkQBRAKEAMQBA%3D%3D"); // songs
      List<Song> out = new ArrayList<>();
      JsonObject json = post(MUSIC_API + "search?prettyPrint=false", "visitor", MUSIC, body);

      for (int page = 0; page < 6; page++) {
         collectSongs(json, out, count);
         if (out.size() >= count) {
            break;
         }

         JsonElement next = find(json, "nextContinuationData");
         String token = next != null && next.isJsonObject() ? string(next.getAsJsonObject(), "continuation") : "";
         if (token.isEmpty()) {
            break;
         }

         String encoded = java.net.URLEncoder.encode(token, StandardCharsets.UTF_8);
         json = post(MUSIC_API + "search?prettyPrint=false&ctoken=" + encoded + "&continuation=" + encoded + "&type=next",
            "visitor", MUSIC, new JsonObject());
      }

      return out;
   }

   /** A playlist found by name. */
   public record Found(String id, String title, String by, String art) {
   }

   public static List<Found> searchPlaylists(String query) throws IOException {
      JsonObject body = new JsonObject();
      body.addProperty("query", query);
      body.addProperty("params", "EgeKAQQoAEABagoQAxAEEAoQCRAF"); // community playlists
      List<Found> out = new ArrayList<>();
      collectPlaylists(post(MUSIC_API + "search?prettyPrint=false", "visitor", MUSIC, body), out);
      return out;
   }

   private static void collectPlaylists(JsonElement node, List<Found> out) {
      if (node.isJsonArray()) {
         node.getAsJsonArray().forEach(e -> collectPlaylists(e, out));
      } else if (node.isJsonObject()) {
         for (Map.Entry<String, JsonElement> entry : node.getAsJsonObject().entrySet()) {
            if (!entry.getKey().equals("musicResponsiveListItemRenderer") || !entry.getValue().isJsonObject()) {
               collectPlaylists(entry.getValue(), out);
               continue;
            }

            JsonObject item = entry.getValue().getAsJsonObject();
            JsonElement endpoint = item.get("navigationEndpoint");
            JsonElement id = endpoint == null ? null : find(endpoint, "browseId");
            JsonElement columns = item.get("flexColumns");
            if (id == null || !id.getAsString().startsWith("VL") || columns == null || columns.getAsJsonArray().size() < 2) {
               continue;
            }

            JsonElement thumbs = find(item, "thumbnails");
            String art = "";
            if (thumbs != null && !thumbs.getAsJsonArray().isEmpty()) {
               art = string(thumbs.getAsJsonArray().get(thumbs.getAsJsonArray().size() - 1).getAsJsonObject(), "url")
                  .replaceAll("=w\\d+-h\\d+", "=w300-h300");
            }

            String title = text(find(columns.getAsJsonArray().get(0), "text"));
            if (!title.isEmpty()) {
               out.add(new Found(id.getAsString().substring(2), title, text(find(columns.getAsJsonArray().get(1), "text")), art));
            }
         }
      }
   }

   /** Songs of a public or unlisted playlist (anyone's), without signing in. */
   public static List<Song> playlist(String listId, int count) throws IOException {
      JsonObject body = new JsonObject();
      body.addProperty("browseId", listId.startsWith("VL") ? listId : "VL" + listId);
      List<Song> out = new ArrayList<>();
      JsonObject json = post(MUSIC_API + "browse?prettyPrint=false", "visitor", MUSIC, body);

      for (int page = 0; page < 6; page++) {
         collectSongs(json, out, count);
         if (out.size() >= count) {
            break;
         }

         // long playlists continue either through a token in the body or the older URL parameters
         JsonElement command = find(json, "continuationCommand");
         JsonElement old = find(json, "nextContinuationData");
         if (command != null && command.isJsonObject()) {
            JsonObject next = new JsonObject();
            next.addProperty("continuation", string(command.getAsJsonObject(), "token"));
            json = post(MUSIC_API + "browse?prettyPrint=false", "visitor", MUSIC, next);
         } else if (old != null && old.isJsonObject()) {
            String encoded = java.net.URLEncoder.encode(string(old.getAsJsonObject(), "continuation"), StandardCharsets.UTF_8);
            json = post(MUSIC_API + "browse?prettyPrint=false&ctoken=" + encoded + "&continuation=" + encoded + "&type=next",
               "visitor", MUSIC, new JsonObject());
         } else {
            break;
         }
      }

      return out;
   }

   private static JsonElement find(JsonElement node, String key) {
      if (node.isJsonArray()) {
         for (JsonElement e : node.getAsJsonArray()) {
            JsonElement found = find(e, key);
            if (found != null) {
               return found;
            }
         }
      } else if (node.isJsonObject()) {
         JsonObject o = node.getAsJsonObject();
         if (o.has(key)) {
            return o.get(key);
         }

         for (Map.Entry<String, JsonElement> entry : o.entrySet()) {
            JsonElement found = find(entry.getValue(), key);
            if (found != null) {
               return found;
            }
         }
      }

      return null;
   }

   private static void collectSongs(JsonElement node, List<Song> out, int max) {
      if (out.size() >= max) {
         return;
      }

      if (node.isJsonArray()) {
         node.getAsJsonArray().forEach(e -> collectSongs(e, out, max));
      } else if (node.isJsonObject()) {
         for (Map.Entry<String, JsonElement> entry : node.getAsJsonObject().entrySet()) {
            if (entry.getKey().equals("musicResponsiveListItemRenderer") && entry.getValue().isJsonObject()) {
               Song song = song(entry.getValue().getAsJsonObject());
               if (song != null && out.size() < max && out.stream().noneMatch(s -> s.id().equals(song.id()))) {
                  out.add(song);
               }
            } else {
               collectSongs(entry.getValue(), out, max);
            }
         }
      }
   }

   private static Song song(JsonObject item) {
      JsonElement data = find(item, "playlistItemData");
      JsonElement columns = item.get("flexColumns");
      String id = data != null && data.isJsonObject() ? string(data.getAsJsonObject(), "videoId") : "";
      if (id.isEmpty() || columns == null || !columns.isJsonArray() || columns.getAsJsonArray().size() < 2) {
         return null;
      }

      String title = text(find(columns.getAsJsonArray().get(0), "text"));
      // search: "Artist • Album • 3:21"; playlists keep the duration (and album) in their own columns
      String[] parts = text(find(columns.getAsJsonArray().get(1), "text")).split(" \u2022 ");
      JsonElement fixed = item.get("fixedColumns");
      int seconds;
      String album;
      if (fixed != null && fixed.isJsonArray() && !fixed.getAsJsonArray().isEmpty()) {
         seconds = seconds(text(find(fixed.getAsJsonArray().get(0), "text")).trim());
         album = columns.getAsJsonArray().size() > 2 ? text(find(columns.getAsJsonArray().get(2), "text")) : "";
      } else {
         seconds = seconds(parts[parts.length - 1].trim());
         album = parts.length > 2 ? parts[parts.length - 2].trim() : "";
      }
      String art = "";
      JsonElement thumbs = find(item, "thumbnails");
      if (thumbs != null && thumbs.isJsonArray() && !thumbs.getAsJsonArray().isEmpty()) {
         JsonArray list = thumbs.getAsJsonArray();
         art = string(list.get(list.size() - 1).getAsJsonObject(), "url").replaceAll("=w\\d+-h\\d+", "=w300-h300");
      }

      return title.isEmpty() || seconds <= 0 ? null : new Song(id, title, parts[0].trim(), album, seconds, art);
   }

   // ---------------------------------------------------------------- search

   public static List<Track> search(String query, int count) throws IOException {
      JsonObject body = new JsonObject();
      body.addProperty("query", query);
      body.addProperty("params", "EgIQAQ%3D%3D"); // videos only
      List<Track> out = new ArrayList<>();
      JsonObject json = post("search", WEB, body);

      for (int page = 0; page < 6 && out.size() < count; page++) {
         collect(json, "videoRenderer", out, count);
         String token = continuation(json);
         if (token.isEmpty() || out.size() >= count) {
            break;
         }

         JsonObject next = new JsonObject();
         next.addProperty("continuation", token);
         json = post("search", WEB, next);
      }

      return out;
   }

   /** The mix YouTube builds for a video, used by autoplay. */
   public static List<Track> related(String videoId, int count) throws IOException {
      JsonObject body = new JsonObject();
      body.addProperty("videoId", videoId);
      body.addProperty("playlistId", "RD" + videoId);
      List<Track> out = new ArrayList<>();
      collect(post("next", WEB, body), "playlistPanelVideoRenderer", out, count);
      return out;
   }

   static void collect(JsonElement node, String renderer, List<Track> out, int max) {
      if (node == null || out.size() >= max) {
         return;
      }

      if (node.isJsonArray()) {
         node.getAsJsonArray().forEach(e -> collect(e, renderer, out, max));
      } else if (node.isJsonObject()) {
         for (Map.Entry<String, JsonElement> entry : node.getAsJsonObject().entrySet()) {
            if (entry.getKey().equals(renderer) && entry.getValue().isJsonObject()) {
               JsonObject v = entry.getValue().getAsJsonObject();
               String id = string(v, "videoId");
               int seconds = seconds(text(v.get("lengthText")));
               // no length means a live stream, which cannot be downloaded
               if (!id.isEmpty() && seconds > 0 && out.size() < max && out.stream().noneMatch(t -> t.id().equals(id))) {
                  JsonElement owner = v.has("ownerText") ? v.get("ownerText") : v.get("shortBylineText");
                  out.add(new Track(id, text(v.get("title")), text(owner), seconds));
               }
            } else {
               collect(entry.getValue(), renderer, out, max);
            }
         }
      }
   }

   private static String continuation(JsonElement node) {
      if (node.isJsonArray()) {
         for (JsonElement e : node.getAsJsonArray()) {
            String found = continuation(e);
            if (!found.isEmpty()) {
               return found;
            }
         }
      } else if (node.isJsonObject()) {
         JsonObject o = node.getAsJsonObject();
         if (o.has("continuationCommand")) {
            return string(o.getAsJsonObject("continuationCommand"), "token");
         }

         for (Map.Entry<String, JsonElement> entry : o.entrySet()) {
            String found = continuation(entry.getValue());
            if (!found.isEmpty()) {
               return found;
            }
         }
      }

      return "";
   }

   private static String text(JsonElement e) {
      if (e == null || !e.isJsonObject()) {
         return "";
      }

      JsonObject o = e.getAsJsonObject();
      if (o.has("simpleText")) {
         return string(o, "simpleText");
      }

      StringBuilder b = new StringBuilder();
      if (o.has("runs")) {
         o.getAsJsonArray("runs").forEach(r -> b.append(string(r.getAsJsonObject(), "text")));
      }

      return b.toString();
   }

   static int seconds(String clock) {
      int total = 0;
      for (String part : clock.split(":")) {
         if (!part.matches("\\d{1,3}")) {
            return 0;
         }

         total = total * 60 + Integer.parseInt(part);
      }

      return total;
   }

   // ---------------------------------------------------------------- download

   /** Downloads the audio of exactly this video into target, retrying with a fresh session before giving up. */
   public static void download(String videoId, Path target, java.util.function.BooleanSupplier cancelled) throws IOException {
      IOException last = null;

      for (Client client : new Client[]{VISIONOS, VISIONOS, ANDROID_VR}) {
         Path part = target.resolveSibling(target.getFileName() + "." + System.nanoTime() + ".part");
         try {
            fetch(streamUrl(videoId, client), client, part, cancelled);
            Files.move(part, target, StandardCopyOption.REPLACE_EXISTING);
            return;
         } catch (IOException e) {
            Files.deleteIfExists(part);
            if (cancelled.getAsBoolean()) {
               throw e;
            }

            last = e;
            visitorData = ""; // a flagged session is a common cause of 403
         }
      }

      throw last;
   }

   private static String streamUrl(String videoId, Client client) throws IOException {
      JsonObject body = new JsonObject();
      body.addProperty("videoId", videoId);
      body.addProperty("contentCheckOk", true);
      body.addProperty("racyCheckOk", true);
      JsonObject json = post("player", client, body);
      JsonObject details = json.has("videoDetails") ? json.getAsJsonObject("videoDetails") : null;
      if (details != null && !videoId.equals(string(details, "videoId"))) {
         throw new IOException("YouTube membalas video yang berbeda");
      }

      JsonObject data = json.has("streamingData") ? json.getAsJsonObject("streamingData") : null;
      if (data == null) {
         JsonObject status = json.has("playabilityStatus") ? json.getAsJsonObject("playabilityStatus") : new JsonObject();
         String reason = string(status, "reason");
         throw new IOException(reason.isEmpty() ? "Video tidak bisa diputar" : reason);
      }

      String url = pick(data, "adaptiveFormats", 140);
      if (url.isEmpty()) {
         url = pick(data, "formats", 18);
      }

      if (url.isEmpty()) {
         throw new IOException("Tidak ada format audio yang didukung");
      }

      return url;
   }

   /** Videos with dubbed audio list itag 140 once per language; take the original one. */
   private static String pick(JsonObject data, String list, int itag) {
      String any = "";
      JsonArray formats = data.has(list) ? data.getAsJsonArray(list) : new JsonArray();
      for (JsonElement e : formats) {
         JsonObject f = e.getAsJsonObject();
         if (f.has("itag") && f.get("itag").getAsInt() == itag && f.has("url")) {
            JsonObject track = f.has("audioTrack") ? f.getAsJsonObject("audioTrack") : null;
            if (track == null || track.has("audioIsDefault") && track.get("audioIsDefault").getAsBoolean()) {
               return string(f, "url");
            }

            if (any.isEmpty()) {
               any = string(f, "url");
            }
         }
      }

      return any;
   }

   /** Bounded ranges: open-ended requests get throttled or refused. */
   private static void fetch(String url, Client client, Path file, java.util.function.BooleanSupplier cancelled) throws IOException {
      long position = 0L;
      long total = -1L;
      Files.createDirectories(file.getParent());

      try (OutputStream out = Files.newOutputStream(file)) {
         byte[] buf = new byte[16384];
         while (total < 0L || position < total) {
            HttpURLConnection c = open(url, client);
            c.setRequestProperty("Range", "bytes=" + position + "-" + (position + CHUNK - 1));
            try {
               int code = c.getResponseCode();
               if (code != 206 && !(code == 200 && position == 0L)) {
                  throw new IOException("HTTP " + code);
               }

               String range = c.getHeaderField("Content-Range");
               total = code == 200 ? c.getContentLengthLong() : Long.parseLong(range.substring(range.lastIndexOf('/') + 1));
               if (total <= 0L || total > MAX_BYTES) {
                  throw new IOException("Ukuran audio tidak wajar");
               }

               long before = position;
               try (InputStream in = c.getInputStream()) {
                  int n;
                  while ((n = in.read(buf)) > 0) {
                     if (cancelled.getAsBoolean()) {
                        throw new IOException("Dibatalkan");
                     }

                     out.write(buf, 0, n);
                     position += n;
                  }
               }

               if (position == before) {
                  throw new IOException("Stream audio terpotong");
               }
            } finally {
               c.disconnect();
            }
         }
      }
   }

   // ---------------------------------------------------------------- http

   private static HttpURLConnection open(String url, Client client) throws IOException {
      HttpURLConnection c = (HttpURLConnection)URI.create(url).toURL().openConnection();
      c.setConnectTimeout(8000);
      c.setReadTimeout(15000);
      c.setRequestProperty("User-Agent", client.userAgent());
      return c;
   }

   private static JsonObject post(String endpoint, Client client, JsonObject body) throws IOException {
      return post(API + endpoint + "?prettyPrint=false", endpoint, client, body);
   }

   private static JsonObject post(String url, String endpoint, Client client, JsonObject body) throws IOException {
      JsonObject info = new JsonObject();
      info.addProperty("clientName", client.name());
      info.addProperty("clientVersion", client.version());
      info.addProperty("userAgent", client.userAgent());
      info.addProperty("hl", "en");
      info.addProperty("gl", "US");
      client.extra().forEach(info::addProperty);
      String visitor = endpoint.equals("visitor_id") ? "" : visitor();
      if (!visitor.isEmpty()) {
         info.addProperty("visitorData", visitor);
      }

      JsonObject context = new JsonObject();
      context.add("client", info);
      body.add("context", context);

      HttpURLConnection c = open(url, client);
      try {
         c.setDoOutput(true);
         c.setRequestProperty("Content-Type", "application/json");
         c.setRequestProperty("Origin", url.startsWith(MUSIC_API) ? "https://music.youtube.com" : "https://www.youtube.com");
         c.setRequestProperty("X-YouTube-Client-Name", String.valueOf(client.id()));
         c.setRequestProperty("X-YouTube-Client-Version", client.version());
         if (!visitor.isEmpty()) {
            c.setRequestProperty("X-Goog-Visitor-Id", visitor);
         }

         try (OutputStream out = c.getOutputStream()) {
            out.write(body.toString().getBytes(StandardCharsets.UTF_8));
         }

         if (c.getResponseCode() != 200) {
            throw new IOException("YouTube " + endpoint + " HTTP " + c.getResponseCode());
         }

         try (InputStream in = c.getInputStream()) {
            return JsonParser.parseString(new String(in.readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject();
         }
      } catch (RuntimeException e) {
         throw new IOException("Balasan YouTube tidak dikenali", e);
      } finally {
         c.disconnect();
      }
   }

   private static synchronized String visitor() {
      if (visitorData.isEmpty()) {
         try {
            JsonObject json = post("visitor_id", WEB, new JsonObject());
            visitorData = string(json.getAsJsonObject("responseContext"), "visitorData");
         } catch (Exception ignored) {
         }
      }

      return visitorData;
   }

   private static String string(JsonObject o, String key) {
      JsonElement e = o == null ? null : o.get(key);
      return e != null && !e.isJsonNull() ? e.getAsString() : "";
   }
}
