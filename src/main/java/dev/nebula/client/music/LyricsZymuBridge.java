package dev.nebula.client.music;

/**
 * Keeps Nebula's Mojang-mapped source set independent from the imported
 * intermediary-mapped LyricsZymu source set.
 */
public final class LyricsZymuBridge {
    private static final String RUNTIME = "Dev.lyricszymu.LyricsZymuRuntime";

    private LyricsZymuBridge() {}

    public static void initialize() { invoke("initialize"); }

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

    public static void configureYouTube(String clientId) {
        invoke("setYouTubeClientId", new Class<?>[]{String.class}, new Object[]{clientId});
    }

    public static void loginYouTube() { invoke("loginYouTube"); }
    public static void logoutYouTube() { invoke("logoutYouTube"); }
    public static String youtubePlaylistSummary() { return String.valueOf(invokeResult("youtubePlaylistSummary")); }
    public static void refreshYouTubePlaylists() { invoke("refreshYouTubePlaylists"); }
    public static void loadPublicYouTubePlaylist(String input) {
        invoke("loadPublicYouTubePlaylist", new Class<?>[]{String.class}, new Object[]{input});
    }
    public static String youtubeStatus() { return String.valueOf(invokeResult("youtubeStatus")); }
    public static String youtubeError() { return String.valueOf(invokeResult("youtubeError")); }
    public static String youtubeClientId() { return String.valueOf(invokeResult("youtubeClientId")); }

    public static int youtubePlaylistCount() {
        Object value = invokeResult("youtubePlaylistCount");
        return value instanceof Number number ? number.intValue() : 0;
    }

    private static void invoke(String method) {
        invoke(method, new Class<?>[0], new Object[0]);
    }

    private static void invoke(String method, Class<?>[] types, Object[] args) {
        try {
            Class<?> runtime = Class.forName(RUNTIME);
            runtime.getMethod(method, types).invoke(null, args);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Unable to call LyricsZymu runtime method: " + method, exception);
        }
    }

    private static Object invokeResult(String method) {
        try {
            Class<?> runtime = Class.forName(RUNTIME);
            return runtime.getMethod(method).invoke(null);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Unable to call LyricsZymu runtime method: " + method, exception);
        }
    }
}
