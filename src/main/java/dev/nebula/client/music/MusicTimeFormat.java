package dev.nebula.client.music;

public final class MusicTimeFormat {
    private MusicTimeFormat() {}

    public static String format(long milliseconds) {
        long totalSeconds = Math.max(0L, milliseconds) / 1000L;
        long minutes = totalSeconds / 60L;
        long seconds = totalSeconds % 60L;
        return minutes + ":" + (seconds < 10L ? "0" : "") + seconds;
    }

    public static float progress(long positionMs, long durationMs) {
        if (durationMs <= 0L) return 0.0F;
        return Math.max(0.0F, Math.min(1.0F, (float) positionMs / (float) durationMs));
    }
}
