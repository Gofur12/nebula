package dev.nebula.client.ui.menu;

/** Menentukan frame background yang tampil: 228 frame, 24 fps, berulang. */
public final class MenuBackgroundClock {
    public static final int FRAMES = 228;
    public static final int FPS = 24;

    private MenuBackgroundClock() {}

    public static int frame(long millis) {
        return (int) Math.floorMod(millis * FPS / 1000L, (long) FRAMES) + 1;
    }

    /** Path di dalam namespace "nebula". */
    public static String path(long millis) {
        return String.format(java.util.Locale.ROOT, "textures/gui/menu_bg/frame_%03d.png", frame(millis));
    }

    public static String pathOf(int frame) {
        return String.format(java.util.Locale.ROOT, "textures/gui/menu_bg/frame_%03d.png", frame);
    }

    /** 0..1: jarak waktu menuju frame berikutnya, untuk pembauran. */
    public static float blend(long millis) {
        return (millis * FPS % 1000L) / 1000f;
    }
}
