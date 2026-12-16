package dev.nebula.client.music;

import net.fabricmc.loader.api.FabricLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/** Owns Music Hub providers and their background polling lifecycle. */
public final class MusicHubRuntime {
    private static final MusicProviderRegistry REGISTRY = new MusicProviderRegistry();
    private static final MobileBridgeProvider ANDROID = new MobileBridgeProvider(loadEndpoint(), loadPort());
    private static ScheduledExecutorService executor;
    private static boolean initialized;
    private MusicHubRuntime() {}

    public static synchronized void initialize() {
        if (initialized) return;
        initialized = true;
        REGISTRY.register(ANDROID);
        ANDROID.start();
        executor = Executors.newSingleThreadScheduledExecutor(task -> {
            Thread thread = new Thread(task, "Nebula-MusicBridge");
            thread.setDaemon(true);
            return thread;
        });
        executor.scheduleWithFixedDelay(() -> {
            ANDROID.refresh();
            REGISTRY.pollSelected();
            MusicLyricsStore.refresh(state().current());
        }, 0L, 2L, TimeUnit.SECONDS);
    }

    public static MusicPlaybackState state() { return REGISTRY.state(); }
    public static MusicProviderRegistry registry() { return REGISTRY; }
    public static String providerStatus() { return ANDROID.status(); }
    public static String receiverAddress() { return ANDROID.receiverAddress(); }
    public static MusicLyrics lyrics() { return MusicLyricsStore.current(); }
    public static void playPause() { ANDROID.playPause(); }
    public static void next() { ANDROID.next(); }
    public static void previous() { ANDROID.previous(); }
    public static void seek(long positionMs) { ANDROID.seek(positionMs); }

    public static synchronized void close() {
        if (executor != null) { executor.shutdownNow(); executor = null; }
        REGISTRY.close();
        initialized = false;
    }

    private static int loadPort() {
        Path config = FabricLoader.getInstance().getConfigDir().resolve("nebula").resolve("music-bridge.json");
        try {
            if (Files.isRegularFile(config)) {
                String value = Files.readString(config, StandardCharsets.UTF_8).trim();
                if (!value.isEmpty() && !value.startsWith("http://") && !value.startsWith("https://")) {
                    var json = com.google.gson.JsonParser.parseString(value).getAsJsonObject();
                    if (json.has("commandPort")) return Math.max(1025, Math.min(65534, json.get("commandPort").getAsInt()));
                }
            }
        } catch (Exception ignored) {}
        return 8765;
    }

    private static String loadEndpoint() {
        Path config = FabricLoader.getInstance().getConfigDir().resolve("nebula").resolve("music-bridge.json");
        try {
            if (Files.isRegularFile(config)) {
                String value = Files.readString(config, StandardCharsets.UTF_8).trim();
                if (!value.isEmpty()) {
                    if (value.startsWith("http://") || value.startsWith("https://")) return value;
                    var json = com.google.gson.JsonParser.parseString(value).getAsJsonObject();
                    if (json.has("endpoint")) return json.get("endpoint").getAsString();
                }
            } else {
                Files.createDirectories(config.getParent());
                Files.writeString(config, "{\n  \"endpoint\": \"http://127.0.0.1:3000/api/bridge/state\",\n  \"commandPort\": 8765\n}\n", StandardCharsets.UTF_8);
            }
        } catch (Exception ignored) {}
        return "http://127.0.0.1:3000/api/bridge/state";
    }
}
