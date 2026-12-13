package Dev.lyricszymu.util;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.StringJoiner;
import java.util.concurrent.TimeoutException;

public final class Http {
   public static final String USER_AGENT = "LyricsZymu/1.0 (Minecraft mod; https://modrinth.com/mod/lyricszymu)";
   public static final ThreadLocal<Long> DEADLINE = new ThreadLocal<>();

   private Http() {
   }

   public static String enc(String s) {
      return URLEncoder.encode(s == null ? "" : s, StandardCharsets.UTF_8);
   }

   public static String query(Map<String, String> params) {
      StringJoiner j = new StringJoiner("&");
      params.forEach((k, v) -> {
         if (v != null) {
            j.add(enc(k) + "=" + enc(v));
         }
      });
      return j.toString();
   }

   public static Http.Response get(String url, Map<String, String> headers) throws Exception {
      return request("GET", url, headers, null, 8000);
   }

   public static byte[] getBytes(String url) throws Exception {
      HttpURLConnection connection = open("GET", url, null, 10000);
      try {
         int status = connection.getResponseCode();
         if (status != HttpURLConnection.HTTP_OK) return null;
         try (InputStream in = connection.getInputStream(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            in.transferTo(out);
            return out.toByteArray();
         }
      } finally {
         connection.disconnect();
      }
   }

   public static Http.Response send(String method, String url, Map<String, String> headers, String form) throws Exception {
      return request(method, url, headers, form, 10000);
   }

   private static Http.Response request(String method, String url, Map<String, String> headers, String body, int defaultTimeout) throws Exception {
      int timeout = defaultTimeout;
      Long deadline = DEADLINE.get();
      if (deadline != null) {
         long remaining = deadline - System.currentTimeMillis();
         if (remaining < 300L) throw new TimeoutException("lyrics search time is up");
         timeout = (int)Math.min(timeout, remaining);
      }

      HttpURLConnection connection = open(method, url, headers, timeout);
      try {
         if (body != null && !body.isEmpty()) {
            connection.setDoOutput(true);
            if (headers == null || !headers.keySet().stream().anyMatch(k -> "content-type".equalsIgnoreCase(k))) {
               connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
            }
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            connection.setFixedLengthStreamingMode(bytes.length);
            try (OutputStream out = connection.getOutputStream()) {
               out.write(bytes);
            }
         }

         int status = connection.getResponseCode();
         InputStream stream = status >= 400 ? connection.getErrorStream() : connection.getInputStream();
         String response = "";
         if (stream != null) {
            try (InputStream in = stream; ByteArrayOutputStream out = new ByteArrayOutputStream()) {
               in.transferTo(out);
               response = out.toString(StandardCharsets.UTF_8);
            }
         }
         return new Http.Response(status, response);
      } finally {
         connection.disconnect();
      }
   }

   private static HttpURLConnection open(String method, String url, Map<String, String> headers, int timeout) throws Exception {
      HttpURLConnection connection = (HttpURLConnection)URI.create(url).toURL().openConnection();
      connection.setRequestMethod(method);
      connection.setConnectTimeout(timeout);
      connection.setReadTimeout(timeout);
      connection.setInstanceFollowRedirects(true);
      connection.setRequestProperty("User-Agent", USER_AGENT);
      connection.setRequestProperty("Accept", "application/json");
      if (headers != null) headers.forEach(connection::setRequestProperty);
      return connection;
   }

   public record Response(int code, String body) {
   }
}
