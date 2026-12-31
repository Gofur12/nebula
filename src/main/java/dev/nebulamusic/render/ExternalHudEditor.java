package dev.nebulamusicmusic.render;

/**
 * Titik sambung untuk elemen HUD yang dikelola client utama (overlay custom). Tipe grafis
 * sengaja Object karena modul ini memakai nama intermediary.
 */
public interface ExternalHudEditor {
    void render(Object graphics, int mouseX, int mouseY, int screenWidth, int screenHeight);

    boolean press(double x, double y, int screenWidth, int screenHeight);

    boolean drag(double x, double y, int screenWidth, int screenHeight);

    boolean release();

    boolean scroll(double x, double y, double amount, int screenWidth, int screenHeight);

    /** Opens the overlay list and settings; parentScreen is the screen to return to. */
    void openManager(Object parentScreen);

    final class Holder {
        public static volatile ExternalHudEditor current;

        private Holder() {}
    }
}
