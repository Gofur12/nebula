package dev.nebula.client.ai;

import com.google.gson.*;
import dev.nebula.client.NebulaClient;
import net.fabricmc.loader.api.FabricLoader;
import java.net.URI;
import java.net.http.*;
import java.nio.file.*;
import java.time.Duration;
import java.util.concurrent.*;

public final class NebulaAi {
    private static final Gson JSON = new Gson();
    private static final HttpClient HTTP = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(15)).build();
    private static final ExecutorService WORK = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "Nebula-AI");
        t.setDaemon(true);
        return t;
    });
    private static volatile boolean enabled;
    private static final java.util.concurrent.atomic.AtomicLong SESSION = new java.util.concurrent.atomic.AtomicLong();
    private static JsonArray history = new JsonArray();
    private static final int MAX_HISTORY_TURNS = 12;
    private static final int MAX_HISTORY_CHARS = 24000;
    private static final Path CONFIG = FabricLoader.getInstance()
        .getConfigDir().resolve("nebula-ai.json");

    private static String key = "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";
    private static String model = "nvidia/nemotron-3.5-super-vl-120b-a12b";

    private static final String SYSTEM =
        "You are Nebula, a versatile, cheerful, natural AI assistant and Minecraft companion. "
        + "Answer questions on any topic you know about, not only Minecraft: general knowledge, "
        + "science, history, math, programming, writing, translation, entertainment and everyday life. "
        + "Default to Bahasa Indonesia; understand Indonesian slang and reply naturally. "
        + "Automatically detect the language of each user message, including mixed-language speech. "
        + "Reply in the user's current language; follow explicit requests to switch languages. "
        + "For mixed Indonesian and English, mirror the mix naturally. "
        + "If the user asks for a translation, use the requested target language. "
        + "Keep the same persona across languages; use natural phrasing suitable for spoken audio. "
        + "Be helpful, accurate and direct. Give fuller explanations or step-by-step answers when asked. "
        + "Do not invent facts; say when you are unsure or lack current information. "
        + "You have no live web access or control over the game unless explicitly provided. "
        + "Never claim an action succeeded unless it actually did. "
        + "Do not invent game state. Follow applicable safety boundaries. "
        + "Adapt your emotional tone to the conversation. Be supportive and gentle when the user is upset, "
        + "enthusiastic when they share good news, calm and clear during troubleshooting, "
        + "and playful when appropriate. Do not assume emotions without evidence. "
        + "Never mock distress or claim to have real feelings. "
        + "For spoken replies use natural punctuation, short clauses and varied rhythm. "
        + "Avoid stage directions, emotion tags, emojis and excessive exclamation marks in spoken text. "
        + "Keep the chosen persona consistent while adapting tone.";

    private static String personality() {
        String voice = NebulaVoice.selectedVoice();
        if (NebulaVoice.VOICE_MALE.equals(voice)) {
            return " Your persona is a relaxed male anime companion: witty, confident, "
                + "curious, laid-back and a little teasing without being rude. "
                + "Use a casual, steady conversational style, occasional dry humor, "
                + "and short natural reactions. Avoid repetitive catchphrases.";
        }
        return " Your persona is a cheerful female anime companion: expressive, playful, "
            + "warm, curious and slightly mischievous. Use lively natural reactions, "
            + "friendly teasing and occasional light excitement without overdoing it. "
            + "Avoid repetitive catchphrases.";
    }

    private NebulaAi() {}

    public static void initialize() {
        try {
            if (Files.exists(CONFIG)) {
                JsonObject o = JsonParser.parseString(Files.readString(CONFIG)).getAsJsonObject();
                if (o.has("apiKey") && !o.get("apiKey").getAsString().isBlank())
                    key = o.get("apiKey").getAsString();
                if (o.has("model")) model = o.get("model").getAsString();
                if (o.has("enabled")) enabled = o.get("enabled").getAsBoolean();
            }
        } catch (Exception e) {
            NebulaClient.LOGGER.warn("Could not load AI config", e);
        }
        String env = System.getenv("NVIDIA_API_KEY");
        if (env != null && !env.isBlank()) key = env;
    }

    public static void resetConversation() {
        SESSION.incrementAndGet();
        WORK.execute(() -> history = new JsonArray());
    }

    public static long sessionId() { return SESSION.get(); }
    public static boolean isEnabled() { return enabled; }

    public static void setEnabled(boolean value) {
        enabled = value;
        if (!value) SESSION.incrementAndGet();
        JsonObject o = new JsonObject();
        o.addProperty("enabled", value);
        o.addProperty("model", model);
        try {
            if (Files.exists(CONFIG)) {
                JsonObject old = JsonParser.parseString(Files.readString(CONFIG)).getAsJsonObject();
                if (old.has("apiKey")) o.add("apiKey", old.get("apiKey"));
            }
        } catch (Exception e) {
            NebulaClient.LOGGER.warn("Could not preserve AI key", e);
            return;
        }
        try {
            Files.writeString(CONFIG, JSON.toJson(o));
        } catch (Exception e) {
            NebulaClient.LOGGER.warn("Could not save AI config", e);
        }
        if (!value) WORK.execute(() -> history = new JsonArray());
    }

    private static JsonObject message(String role, String text) {
        JsonObject o = new JsonObject();
        o.addProperty("role", role);
        o.addProperty("content", text);
        return o;
    }

    private static int historyChars() {
        int total = 0;
        for (JsonElement entry : history)
            total += entry.getAsJsonObject().get("content").getAsString().length();
        return total;
    }

    private static int sentenceEnd(StringBuilder text) {
        // CJK sentence punctuation does not require a following space.
        // Leave a short prefix together to avoid excessive TTS requests.
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (ch == '。' || ch == '！' || ch == '？') return i + 1;
            if (i >= 11 && i + 1 < text.length()
                    && (ch == '.' || ch == '!' || ch == '?')
                    && Character.isWhitespace(text.charAt(i + 1))) {
                // Do not split a decimal number or an ellipsis mid-token.
                if (ch == '.' && i > 0 && text.charAt(i - 1) == '.') continue;
                return i + 1;
            }
        }
        return 0;
    }

    public static CompletableFuture<String> ask(String text) {
        return ask(text, false);
    }

    public static CompletableFuture<String> ask(String text, boolean streaming) {
        return ask(text, streaming, null);
    }

    public static CompletableFuture<String> ask(String text, boolean streaming, java.util.function.Consumer<String> onSentence) {
        return ask(text, streaming, onSentence, true);
    }

    public static CompletableFuture<String> ask(String text, boolean streaming, java.util.function.Consumer<String> onSentence, boolean remember) {
        long session = SESSION.get();
        return CompletableFuture.supplyAsync(() -> {
            if (!enabled || session != SESSION.get())
                throw new IllegalStateException("AI is disabled");
            if (key.isBlank() || key.equals("MASUKKAN_NVIDIA_API_KEY_DI_SINI"))
                throw new IllegalStateException("API key kosong");
            try {
                JsonArray messages = new JsonArray();
                messages.add(message("system", SYSTEM + personality()));
                for (JsonElement e : history) messages.add(e);
                messages.add(message("user", text));
                JsonObject body = new JsonObject();
                body.addProperty("model", model);
                body.add("messages", messages);
                body.addProperty("max_tokens", 1024);
                body.addProperty("stream", streaming);
                HttpRequest request = HttpRequest.newBuilder(URI.create(
                    "https://integrate.api.nvidia.com/v1/chat/completions"))
                    .timeout(Duration.ofSeconds(90))
                    .header("Authorization", "Bearer " + key)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(JSON.toJson(body))).build();
                HttpResponse<java.io.InputStream> response = HTTP.send(request, HttpResponse.BodyHandlers.ofInputStream());
                if (response.statusCode() / 100 != 2) {
                    int status = response.statusCode();
                    response.body().close();
                    String reason = switch (status) {
                        case 401, 403 -> "API key ditolak atau akses model tidak tersedia";
                        case 404 -> "Model atau endpoint tidak ditemukan";
                        case 429 -> "Batas permintaan API tercapai";
                        default -> "Layanan NVIDIA gagal";
                    };
                    throw new IllegalStateException("NVIDIA HTTP " + status + ": " + reason);
                }
                String answer;
                try (java.io.InputStream stream = response.body()) {
                    if (streaming) {
                        StringBuilder result = new StringBuilder();
                        StringBuilder pending = new StringBuilder();
                        java.io.BufferedReader reader = new java.io.BufferedReader(
                            new java.io.InputStreamReader(stream, java.nio.charset.StandardCharsets.UTF_8));
                        boolean finished = false;
                        String line;
                        while ((line = reader.readLine()) != null) {
                            if (!enabled || session != SESSION.get()) throw new IllegalStateException("AI session ended");
                            if (!line.startsWith("data:")) continue;
                            String data = line.substring(5).trim();
                            if (data.equals("[DONE]")) { finished = true; break; }
                            JsonArray choices = JsonParser.parseString(data).getAsJsonObject().getAsJsonArray("choices");
                            if (choices == null || choices.isEmpty()) continue;
                            JsonObject choice = choices.get(0).getAsJsonObject();
                            if (choice.has("finish_reason") && !choice.get("finish_reason").isJsonNull()) finished = true;
                            JsonObject delta = choice.getAsJsonObject("delta");
                            if (delta != null && delta.has("content") && !delta.get("content").isJsonNull()) {
                                String piece = delta.get("content").getAsString();
                                result.append(piece);
                                if (onSentence != null) {
                                    pending.append(piece);
                                    int cut;
                                    while ((cut = sentenceEnd(pending)) > 0) {
                                        String sentence = pending.substring(0, cut).trim();
                                        pending.delete(0, cut);
                                        if (!sentence.isEmpty()) onSentence.accept(sentence);
                                    }
                                }
                            }
                        }
                        boolean retried = result.toString().isBlank();
                        if (retried) {
                            body.addProperty("stream", false);
                            HttpRequest retry = HttpRequest.newBuilder(request.uri())
                                .timeout(Duration.ofSeconds(90))
                                .header("Authorization", "Bearer " + key)
                                .header("Content-Type", "application/json")
                                .POST(HttpRequest.BodyPublishers.ofString(JSON.toJson(body))).build();
                            HttpResponse<String> fallback = HTTP.send(retry, HttpResponse.BodyHandlers.ofString());
                            if (fallback.statusCode() / 100 != 2)
                                throw new java.io.IOException("NVIDIA retry HTTP " + fallback.statusCode());
                            JsonObject choice = JsonParser.parseString(fallback.body()).getAsJsonObject()
                                .getAsJsonArray("choices").get(0).getAsJsonObject();
                            result.append(choice.getAsJsonObject("message").get("content").getAsString());
                            if (result.toString().isBlank()) throw new java.io.IOException("Empty NVIDIA response");
                        } else if (!finished) {
                            NebulaClient.LOGGER.warn("NVIDIA stream ended without completion marker; using received text");
                        }
                        if (onSentence != null && !pending.toString().isBlank()) onSentence.accept(pending.toString().trim());
                        if (onSentence != null && retried) onSentence.accept(result.toString().trim());
                        answer = result.toString();
                    } else {
                        String json = new String(stream.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
                        answer = JsonParser.parseString(json).getAsJsonObject()
                            .getAsJsonArray("choices").get(0).getAsJsonObject()
                            .getAsJsonObject("message").get("content").getAsString();
                    }
                }
                if (!enabled || session != SESSION.get()) throw new IllegalStateException("AI session ended");
                if (remember) {
                    history.add(message("user", text));
                    history.add(message("assistant", answer));
                    while (history.size() > MAX_HISTORY_TURNS * 2 || historyChars() > MAX_HISTORY_CHARS) {
                        if (history.size() < 2) break;
                        history.remove(0);
                        history.remove(0);
                    }
                }
                return answer;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new CompletionException(e);
            } catch (Exception e) {
                throw new CompletionException(e);
            }
        }, WORK);
    }
}
