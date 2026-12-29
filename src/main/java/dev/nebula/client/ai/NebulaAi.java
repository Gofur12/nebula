package dev.nebula.client.ai;

import com.google.gson.*;
import dev.nebula.client.NebulaClient;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

/** Otak asisten: percakapan Groq dengan function calling, jadi model yang menjalankan aksi di game. */
public final class NebulaAi {
    private NebulaAi() {}

    private static final Gson JSON = new Gson();
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(12)).build();
    private static final ExecutorService WORK = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "Nebula-AI");
        t.setDaemon(true);
        return t;
    });
    private static final String[] MODELS = {"openai/gpt-oss-120b", "openai/gpt-oss-20b"};
    private static final int MAX_TURNS = 6;
    private static final int MAX_TOOL_ROUNDS = 3;
    private static final AtomicLong SESSION = new AtomicLong();
    private static final ArrayDeque<String[]> HISTORY = new ArrayDeque<>();
    private static volatile boolean enabled;

    private static final String SYSTEM = """
        Kamu Nebula, asisten di dalam game Minecraft Java 1.21.11 (client Nebula).
        Aturan:
        - Jawab dalam bahasa yang dipakai pemain (default Bahasa Indonesia santai).
        - Jawab langsung ke inti, maksimal 3 kalimat pendek. Tanpa markdown, emoji, atau daftar panjang karena jawaban dibacakan.
        - Untuk memutar atau mengatur musik, mengubah pengaturan, membaca kondisi pemain/dunia, dan waypoint, WAJIB panggil tool. Jangan pernah mengaku sudah melakukan sesuatu tanpa hasil tool yang berhasil.
        - Permintaan lagu apa pun ("puterin lagu X", "pengen denger X", "nyanyiin X") berarti tool music action=play dengan query judul dan penyanyinya.
        - Jangan mengarang kondisi game, koordinat, atau isi inventory. Kalau tidak tahu atau tidak yakin, bilang terus terang.
        - Kalau maksud pemain tidak jelas, tanya balik satu pertanyaan singkat.
        """;

    private static Path config() { return FabricLoader.getInstance().getConfigDir().resolve("nebula-ai.properties"); }

    public static void initialize() {
        try {
            if (Files.exists(config())) {
                var p = new java.util.Properties();
                try (var in = Files.newInputStream(config())) { p.load(in); }
                enabled = Boolean.parseBoolean(p.getProperty("enabled", "false"));
            }
        } catch (Exception e) { NebulaClient.LOGGER.warn("Could not load AI preferences", e); }
    }

    public static boolean isEnabled() { return enabled; }

    public static void setEnabled(boolean value) {
        enabled = value;
        if (!value) SESSION.incrementAndGet();
        var p = new java.util.Properties();
        p.setProperty("enabled", Boolean.toString(value));
        try (var out = Files.newOutputStream(config())) { p.store(out, "Nebula AI preferences"); }
        catch (Exception e) { NebulaClient.LOGGER.warn("Could not save AI preferences", e); }
    }

    public static long sessionId() { return SESSION.get(); }

    /** Membatalkan balasan dan suara yang sedang berjalan tanpa menghapus riwayat. */
    public static void interrupt() { SESSION.incrementAndGet(); }

    public static void resetConversation() {
        SESSION.incrementAndGet();
        WORK.execute(HISTORY::clear);
    }

    private static JsonObject message(String role, String text) {
        JsonObject o = new JsonObject();
        o.addProperty("role", role);
        o.addProperty("content", text);
        return o;
    }

    private static String persona() {
        return NebulaVoice.VOICE_MALE.equals(NebulaVoice.selectedVoice())
            ? "Gaya bicaramu: cowok santai, tenang, sesekali bercanda ringan."
            : "Gaya bicaramu: cewek ceria, hangat, sesekali bercanda ringan.";
    }

    public static CompletableFuture<String> ask(String text) {
        long session = SESSION.get();
        return CompletableFuture.supplyAsync(() -> {
            String key = NebulaVoice.groqApiKey();
            if (key.isBlank()) throw new IllegalStateException("API key Groq kosong. Isi groq= di config/nebula-keys.properties.");
            JsonArray messages = new JsonArray();
            messages.add(message("system", SYSTEM + persona()));
            for (String[] turn : HISTORY) {
                messages.add(message("user", turn[0]));
                messages.add(message("assistant", turn[1]));
            }
            messages.add(message("user", text));
            String done = null;
            String answer = null;
            try {
                for (int round = 0; round <= MAX_TOOL_ROUNDS && answer == null; round++) {
                    if (session != SESSION.get()) throw new IllegalStateException("Dibatalkan.");
                    JsonObject reply = request(key, messages, round < MAX_TOOL_ROUNDS);
                    JsonArray calls = reply.has("tool_calls") && reply.get("tool_calls").isJsonArray()
                        ? reply.getAsJsonArray("tool_calls") : null;
                    if (calls == null || calls.isEmpty()) {
                        answer = reply.has("content") && !reply.get("content").isJsonNull()
                            ? reply.get("content").getAsString().trim() : "";
                        break;
                    }
                    JsonObject assistant = new JsonObject();
                    assistant.addProperty("role", "assistant");
                    assistant.add("tool_calls", calls);
                    messages.add(assistant);
                    for (JsonElement element : calls) {
                        JsonObject call = element.getAsJsonObject();
                        JsonObject function = call.getAsJsonObject("function");
                        if (session != SESSION.get()) throw new IllegalStateException("Dibatalkan.");
                        done = runTool(function.get("name").getAsString(), function.get("arguments").getAsString());
                        JsonObject result = message("tool", done);
                        result.addProperty("tool_call_id", call.get("id").getAsString());
                        messages.add(result);
                    }
                }
            } catch (IllegalStateException e) {
                // Aksinya sudah jalan: laporkan hasilnya walau balasan penutup gagal.
                if (done == null || session != SESSION.get()) throw e;
                answer = done;
            }
            if (answer == null || answer.isBlank()) answer = done != null ? done : "Maaf, aku belum dapat jawabannya. Coba ulangi.";
            answer = answer.replaceAll("[*_`#]+", "").replaceAll("\\s*\\n+\\s*", " ").trim();
            HISTORY.add(new String[] {text, answer});
            while (HISTORY.size() > MAX_TURNS) HISTORY.removeFirst();
            return answer;
        }, WORK);
    }

    private static String runTool(String name, String arguments) {
        try {
            JsonObject args = arguments == null || arguments.isBlank()
                ? new JsonObject() : JsonParser.parseString(arguments).getAsJsonObject();
            // Pencarian lagu menunggu jaringan, jadi tidak boleh di thread render.
            if (name.equals("music")) return NebulaTools.music(args);
            return Minecraft.getInstance().submit(() -> NebulaTools.run(name, args)).get(5, TimeUnit.SECONDS);
        } catch (Exception e) {
            NebulaClient.LOGGER.warn("AI tool {} failed", name, e);
            return "Gagal menjalankan " + name + ".";
        }
    }

    private static JsonObject request(String key, JsonArray messages, boolean tools) {
        int status = 0;
        String problem = "";
        for (String model : MODELS) {
            JsonObject body = new JsonObject();
            body.addProperty("model", model);
            body.add("messages", messages);
            body.addProperty("temperature", 0.35);
            body.addProperty("max_completion_tokens", 900);
            body.addProperty("reasoning_effort", "low");
            body.addProperty("include_reasoning", false);
            body.add("tools", NebulaTools.schema());
            body.addProperty("tool_choice", tools ? "auto" : "none");
            try {
                HttpResponse<String> response = HTTP.send(HttpRequest.newBuilder(URI.create(
                        "https://api.groq.com/openai/v1/chat/completions"))
                    .timeout(Duration.ofSeconds(25))
                    .header("Authorization", "Bearer " + key)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(JSON.toJson(body), StandardCharsets.UTF_8))
                    .build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
                status = response.statusCode();
                if (status / 100 == 2) {
                    return JsonParser.parseString(response.body()).getAsJsonObject()
                        .getAsJsonArray("choices").get(0).getAsJsonObject().getAsJsonObject("message");
                }
                NebulaClient.LOGGER.warn("Groq {} HTTP {}: {}", model, status, response.body());
                if (status == 401 || status == 403) break;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Dibatalkan.");
            } catch (Exception e) {
                problem = e.getClass().getSimpleName();
                NebulaClient.LOGGER.warn("Groq request failed", e);
            }
        }
        throw new IllegalStateException(switch (status) {
            case 401, 403 -> "API key Groq ditolak.";
            case 429 -> "Jatah gratis Groq lagi habis, coba sebentar lagi.";
            case 0 -> "Tidak bisa terhubung ke Groq (" + problem + ").";
            default -> "Layanan AI sedang gagal (HTTP " + status + ").";
        });
    }
}
