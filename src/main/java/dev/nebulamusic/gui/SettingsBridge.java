package dev.nebulamusicmusic.gui;

import dev.nebulamusicmusic.util.Anim;
import java.util.ArrayList;
import java.util.List;

/** Pintu setelan musik untuk halaman Music di Nebula Client. */
public final class SettingsBridge {
    private static NebulaHubScreen host;
    private static List<SettingRow> rows = List.of();
    private static int builtTab = -1;
    private static long builtAt;
    private static boolean stale;

    private SettingsBridge() {}

    /** tab: 0 cepat, 1 lirik, 2 gaya, 3 tambahan, 4 tersimpan. Dipanggil setiap frame. */
    public static List<SettingRow> rows(int tab) {
        Anim.frame();
        if (host == null) {
            host = new NebulaHubScreen();
        }

        long now = System.currentTimeMillis();
        NebulaHubScreen.Tab[] tabs = NebulaHubScreen.Tab.values();
        int index = Math.max(0, Math.min(tabs.length - 1, tab));
        if (stale | host.takeRebuild() || index != builtTab || now - builtAt > 2000L) {
            stale = false;
            builtTab = index;
            builtAt = now;
            rows = Ui.export(Pages.build(tabs[index], host, true), new ArrayList<>(), () -> stale = true);
        }

        return rows;
    }
}
