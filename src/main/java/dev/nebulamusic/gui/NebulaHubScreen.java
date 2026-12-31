package dev.nebulamusicmusic.gui;

import net.minecraft.class_2561;
import net.minecraft.class_437;

/**
 * Layar Nebula Music lama sudah dihapus. Kelas ini hanya mengalihkan pemanggil lama
 * ke halaman Music di Nebula Client.
 */
public class NebulaHubScreen extends class_437 {
    private final class_437 parent;
    private int target = -1;
    private boolean rebuild;

    public NebulaHubScreen() {
        this(null);
    }

    public NebulaHubScreen(class_437 parent) {
        super(class_2561.method_43470("Music"));
        this.parent = parent;
    }

    /** Dipakai HUD Editor saat kembali: langsung ke tab Setelan. */
    NebulaHubScreen resume() {
        this.target = 6;
        return this;
    }

    public void rebuildSoon() {
        this.rebuild = true;
    }

    boolean takeRebuild() {
        boolean value = this.rebuild;
        this.rebuild = false;
        return value;
    }

    public void method_25393() {
        ClientNav.openMusic(this.parent, this.target);
    }

    public enum Tab {
        NOW, LYRICS, STYLE, EXTRA, SAVED
    }
}
