package dev.nebula.client.ui.menu;

/** Menentukan frame background yang tampil: 114 frame, 12 fps, berulang. */
public final class MenuBackgroundClock {
    public static final int FRAMES = 114;
    public static final int FPS = 12;

    private MenuBackgroundClock() {}

    public static int frame(long millis) {
        return (int) Math.floorMod(millis * FPS / 1000L, (long) FRAMES) + 1;
    }

    /** Path di dalam namespace "nebula". */
    public static String path(long millis) {
        return String.format(java.util.Locale.ROOT, "textures/gui/menu_bg/frame_%03d.png", frame(millis));
    }
}
