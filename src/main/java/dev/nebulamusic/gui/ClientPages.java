package dev.nebulamusicmusic.gui;

/** Diisi oleh Nebula Client: membuat layar Music miliknya (objeknya sebuah Screen). */
public final class ClientPages {
    public interface Music {
        /** tab -1 = tab terakhir. */
        Object create(Object parent, int tab);
    }

    public static volatile Music music;

    private ClientPages() {}
}
