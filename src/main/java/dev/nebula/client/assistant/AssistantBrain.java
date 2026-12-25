package dev.nebula.client.assistant;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import com.google.gson.*;

/** Conversational model adapter for local or OpenAI-hosted models.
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
    /** Hosted API key is supplied by the process environment, never saved in config. */
    public static synchronized void askCloud(String model, String prompt) {
        String key = System.getenv("OPENAI_API_KEY");
        if (key == null || key.isBlank()) { reply = "OPENAI_API_KEY belum tersedia di proses game."; return; }
        askInternal("https://api.openai.com/v1/chat/completions", model, prompt, key);
    }
    /** NVIDIA NIM hosted inference. Key must be supplied to the game process. */
    public static synchronized void askNvidia(String key, String prompt) {
        if (key != null) key = key.trim();
        if (key == null || key.isBlank()) { reply = "Masukkan NVIDIA API key di pengaturan."; return; }
        askInternal("https://integrate.api.nvidia.com/v1/chat/completions",
            "nvidia/nemotron-3.5-super-vl-120b-a12b", prompt, key);
    }
    /** Shared server-side AI; no player API key required. */
    public static synchronized void askNebula(String workerUrl, String prompt) {
        if (busy) { reply = "AI masih memproses."; return; }
        if (prompt == null || prompt.isBlank() || prompt.length() > 2000) { reply = "Pesan tidak valid."; return; }
        try {
            URI uri = URI.create(workerUrl.trim().replaceAll("/+$", "") + "/chat");
            if (!"https".equals(uri.getScheme()) || uri.getHost() == null) throw new IllegalArgumentException();
            JsonObject body = new JsonObject();
            body.addProperty("prompt", prompt);
            JsonArray past = new JsonArray();
            for (JsonObject m : history) past.add(m.deepCopy());
            body.add("history", past);
            HttpRequest req = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(90))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(JSON.toJson(body))).build();
            busy = true; reply = "AI sedang berpikir...";
            long ticket = generation;
            HTTP.sendAsync(req, HttpResponse.BodyHandlers.ofString()).whenComplete((response, error) -> {
                synchronized (AssistantBrain.class) {
                    if (ticket != generation) return;
                    busy = false;
                    try {
                        if (error != null) { reply = "Koneksi AI gagal."; return; }
                        if (response.statusCode() != 200) { reply = "Server AI gagal (HTTP " + response.statusCode() + ")."; return; }
                        String answer = JsonParser.parseString(response.body()).getAsJsonObject().get("answer").getAsString();
                        history.add(message("user", prompt)); history.add(message("assistant", answer));
                        while (history.size() > 12) { history.remove(0); history.remove(0); }
                        reply = answer;
                    } catch (RuntimeException e) { reply = "Respons server AI tidak valid."; }
                }
            });
        } catch (RuntimeException e) { reply = "Alamat server AI tidak valid."; }
    }
    public static synchronized void ask(String endpoint, String model, String prompt) {
        askInternal(endpoint, model, prompt, null);
    }
    private static synchronized void askInternal(String endpoint, String model, String prompt, String key) {
        if (busy) { reply = "AI masih memproses."; return; }
        if (prompt == null || prompt.isBlank() || prompt.length() > 2000) { reply = "Pesan tidak valid."; return; }
        URI uri;
        try {
            uri = URI.create(endpoint.trim());
            String host = uri.getHost();
            if (key == null && (!"http".equals(uri.getScheme()) || !("127.0.0.1".equals(host) || "localhost".equals(host) || "[::1]".equals(host))))
                throw new IllegalArgumentException();
        } catch (RuntimeException e) { reply = "Gunakan endpoint HTTP localhost."; return; }
        if (model == null || model.isBlank()) { reply = "Isi nama model AI."; return; }
        JsonArray messages = new JsonArray();
        messages.add(message("system", "You are Nebula, a friendly conversational AI assistant inside Minecraft. Understand Indonesian, English, Japanese and other languages. Reply in the language the user uses unless asked otherwise. Be natural, helpful and concise. Do not claim to play music or perform actions unless actually executed."));
        for (JsonObject m : history) messages.add(m.deepCopy());
        messages.add(message("user", prompt));
        JsonObject body = new JsonObject();
        body.addProperty("model", model); body.add("messages", messages);
        body.addProperty("stream", false);
        HttpRequest request;
        try {
            HttpRequest.Builder builder = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(90))
                .header("Content-Type", "application/json");
            if (key != null) builder.header("Authorization", "Bearer " + key);
            request = builder.POST(HttpRequest.BodyPublishers.ofString(JSON.toJson(body))).build();
        } catch (RuntimeException e) { reply = "Endpoint tidak valid."; return; }
        busy = true; reply = "AI sedang berpikir...";
        long ticket = generation;
        HTTP.sendAsync(request, HttpResponse.BodyHandlers.ofString()).whenComplete((response, error) -> {
            synchronized (AssistantBrain.class) {
                if (ticket != generation) return;
                busy = false;
                try {
                    if (error != null) { reply = "Koneksi AI gagal atau timeout. Coba lagi."; return; }
                    int status = response.statusCode();
                    if (status != 200) {
                        reply = switch (status) {
                            case 401, 403 -> "API key ditolak atau akses model tidak tersedia.";
                            case 429 -> "Batas penggunaan API tercapai. Coba lagi nanti.";
                            case 404 -> "Model AI tidak ditemukan di provider.";
                            default -> "Provider AI gagal (HTTP " + status + ").";
                        };
                        return;
                    }
                    String answer = JsonParser.parseString(response.body()).getAsJsonObject()
                        .getAsJsonArray("choices").get(0).getAsJsonObject()
                        .getAsJsonObject("message").get("content").getAsString();
                    history.add(message("user", prompt)); history.add(message("assistant", answer));
                    while (history.size() > 12) { history.remove(0); history.remove(0); }
                    reply = answer;
                } catch (RuntimeException e) { reply = "AI gagal. Periksa koneksi, API key, kuota, dan model."; }
            }
        });
    }
    private static JsonObject message(String role, String content) {
        JsonObject m = new JsonObject(); m.addProperty("role", role); m.addProperty("content", content); return m;
    }
}
