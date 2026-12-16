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

    public static boolean openScreen() {
        try {
            invoke("openScreen");
            return true;
        } catch (IllegalStateException exception) {
            dev.nebula.client.NebulaClient.LOGGER.error(
                    "Unable to open the imported LyricsZymu Music Hub; Nebula will remain available",
                    exception);
            return false;
        }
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
