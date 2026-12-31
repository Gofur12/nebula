package dev.nebulamusicmusic.gui;

import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_437;

/** Player lama sudah dihapus; dialihkan ke halaman Music di Nebula Client. */
public class PlayerScreen extends class_437 {
    /** Urutan tab lama (Lirik, Playlist, Cari, Musik HP, Antrean, Koleksi) ke urutan halaman baru. */
    private static final int[] TAB_MAP = {5, 1, 0, 2, 4, 3};

    private final class_437 parent;
    private final int target;

    public PlayerScreen() {
        this(null, true, -1);
    }

    public PlayerScreen(class_437 parent, boolean blur) {
        this(parent, blur, -1);
    }

    public PlayerScreen(class_437 parent, boolean blur, int tab) {
        super(class_2561.method_43470("Music"));
        this.parent = parent;
        this.target = tab >= 0 && tab < TAB_MAP.length ? TAB_MAP[tab] : -1;
    }

    public static void openTab(class_437 parent, int tab) {
        class_310.method_1551().method_1507(new PlayerScreen(parent, false, tab));
    }

    public void method_25393() {
        ClientNav.openMusic(this.parent, this.target);
    }
}
