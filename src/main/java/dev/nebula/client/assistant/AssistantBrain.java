package dev.nebula.client.assistant;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import com.google.gson.*;

/** Conversational model adapter for a user-hosted OpenAI-compatible local server.
 * History is held in memory only; requests never block the game thread. */
public final class AssistantBrain {
    private AssistantBrain() {}
    private static final HttpClient HTTP = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(8)).build();
    private static final Gson JSON = new Gson();
    private static final List<JsonObject> history = new ArrayList<>();
    private static volatile String reply = "";
    private static boolean busy;
    private static long generation;
    public static String reply() { return reply; }
    public static synchronized void clear() { generation++; history.clear(); busy = false; reply = ""; }
    public static synchronized void ask(String endpoint, String model, String prompt) {
        if (busy) { reply = "AI masih memproses."; return; }
        if (prompt == null || prompt.isBlank() || prompt.length() > 2000) { reply = "Pesan tidak valid."; return; }
        URI uri;
        try {
            uri = URI.create(endpoint.trim());
            String host = uri.getHost();
            if (!"http".equals(uri.getScheme()) || !("127.0.0.1".equals(host) || "localhost".equals(host) || "[::1]".equals(host)))
                throw new IllegalArgumentException();
        } catch (RuntimeException e) { reply = "Gunakan endpoint HTTP localhost."; return; }
        if (model == null || model.isBlank()) { reply = "Isi nama model AI."; return; }
        JsonArray messages = new JsonArray();
        messages.add(message("system", "You are Nebula, a helpful Minecraft assistant. Reply naturally in the user's language. Do not claim to have performed actions. Keep answers concise."));
        for (JsonObject m : history) messages.add(m.deepCopy());
        messages.add(message("user", prompt));
        JsonObject body = new JsonObject();
        body.addProperty("model", model); body.add("messages", messages);
        body.addProperty("stream", false);
        HttpRequest request;
        try {
            request = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(90))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(JSON.toJson(body))).build();
        } catch (RuntimeException e) { reply = "Endpoint tidak valid."; return; }
        busy = true; reply = "AI sedang berpikir...";
        long ticket = generation;
        HTTP.sendAsync(request, HttpResponse.BodyHandlers.ofString()).whenComplete((response, error) -> {
            synchronized (AssistantBrain.class) {
                if (ticket != generation) return;
                busy = false;
                try {
                    if (error != null || response.statusCode() != 200) throw new IllegalStateException();
                    String answer = JsonParser.parseString(response.body()).getAsJsonObject()
                        .getAsJsonArray("choices").get(0).getAsJsonObject()
                        .getAsJsonObject("message").get("content").getAsString();
                    history.add(message("user", prompt)); history.add(message("assistant", answer));
                    while (history.size() > 12) { history.remove(0); history.remove(0); }
                    reply = answer;
                } catch (RuntimeException e) { reply = "AI gagal. Periksa server lokal dan nama model."; }
            }
        });
    }
    private static JsonObject message(String role, String content) {
        JsonObject m = new JsonObject(); m.addProperty("role", role); m.addProperty("content", content); return m;
    }
}
