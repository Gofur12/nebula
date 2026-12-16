package dev.nebula.client.music;

/**
 * Keeps Nebula's Mojang-mapped source set independent from the imported
 * intermediary-mapped LyricsZymu source set.
 */
public final class LyricsZymuBridge {
    private static final String RUNTIME = "Dev.lyricszymu.LyricsZymuRuntime";

    private LyricsZymuBridge() {}

    public static void initialize() {
        invoke("initialize");
    }

    public static void openScreen() {
        invoke("openScreen");
    }

    private static void invoke(String method) {
        try {
            Class<?> runtime = Class.forName(RUNTIME);
            runtime.getMethod(method).invoke(null);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Unable to call LyricsZymu runtime method: " + method, exception);
        }
    }
}
