package dev.nebula.client.assistant;

import java.lang.reflect.Method;
import java.util.List;

/** Bridge to the separately mapped Music Hub. Called on the client tick. */
public final class AssistantMusic {
    private AssistantMusic() {}
    private static final String HUB = "dev.nebulamusicmusic.media.NativeMusicHub";
    private static final String PLAYER = "dev.nebulamusicmusic.media.NativeAudioPlayer";
    private static Object channel;
    private static String pending;
    private static long deadline;

    private static Object call(Class<?> type, Object target, String name, Class<?>[] args, Object... values)
            throws ReflectiveOperationException {
        Method method = type.getMethod(name, args);
        return method.invoke(target, values);
    }

    public static String search(String query) {
        if (query == null || query.isBlank()) return "Sebutkan judul lagu.";
        try {
            Class<?> hub = Class.forName(HUB);
            Class<?> ct = Class.forName(HUB + "$Channel");
            channel = ct.getEnumConstants()[1]; // YT Music
            call(hub, null, "search", new Class<?>[]{ct, String.class, Runnable.class}, channel, query, null);
            pending = query;
            deadline = System.nanoTime() + 30_000_000_000L;
            return "Mencari " + query;
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            pending = null;
            return "Music Hub tidak tersedia.";
        }
    }

    public static String control(String action) {
        try {
            Class<?> player = Class.forName(PLAYER);
            Object instance = call(player, null, "get", new Class<?>[0]);
            String method = switch (action) {
                case "pause", "resume" -> "playPause";
                case "next" -> "next";
                case "previous" -> "previous";
                case "stop" -> "stop";
                default -> null;
            };
            if (method == null) return "Perintah musik tidak dikenal.";
            if (action.equals("pause") || action.equals("resume")) {
                boolean playing = Boolean.TRUE.equals(call(player, instance, "isPlaying", new Class<?>[0]));
                if ((action.equals("pause") && !playing) || (action.equals("resume") && playing)) return "Status musik sudah sesuai.";
            }
            pending = null;
            call(player, instance, method, new Class<?>[0]);
            return "Music: " + action;
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            return "Music Hub tidak tersedia.";
        }
    }

    public static void tick() {
        if (pending == null) return;
        if (!dev.nebula.client.config.NebulaConfig.get().assistantEnabled || System.nanoTime() > deadline) {
            pending = null;
            return;
        }
        try {
            Class<?> hub = Class.forName(HUB);
            Class<?> ct = Class.forName(HUB + "$Channel");
            if (Boolean.TRUE.equals(call(hub, null, "loading", new Class<?>[0]))) return;
            List<?> tracks = (List<?>) call(hub, null, "tracks", new Class<?>[]{ct}, channel);
            if (tracks != null && !tracks.isEmpty()) {
                Class<?> track = Class.forName(PLAYER + "$NativeTrack");
                call(hub, null, "play", new Class<?>[]{track, ct}, tracks.get(0), channel);
            }
        } catch (ReflectiveOperationException | LinkageError | RuntimeException ignored) {
            // Music Hub may not be present on every installation.
        } finally {
            // Loading returns above before playback; keep the pending request while loading.
        }
        pending = null;
    }
}
