package dev.nebula.client.streamoverlay;

import dev.nebula.client.ui.Ui;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;

/** Overlay library editor. Playback and HUD rendering are not yet connected. */
public final class OverlayPage {
    private static OverlayStore store;
    private static String error = "", editing = "";
    private static volatile String importStatus = "";
    private static volatile boolean importing;
    private static boolean attempted;
    private OverlayPage() {}

    private static void init() {
        if (attempted) return;
        attempted = true;
        try { store = new OverlayStore(FabricLoader.getInstance().getConfigDir()); }
        catch (IOException e) { error = "Cannot load overlay library"; }
    }

    private static void choose() {
        if (importing) return;
        String runtime = System.getProperty("java.runtime.name", "").toLowerCase(java.util.Locale.ROOT);
        String os = System.getProperty("os.name", "").toLowerCase(java.util.Locale.ROOT);
        if (runtime.contains("android") || os.contains("android") || os.contains("linux") &&
                System.getProperty("java.vm.name", "").toLowerCase(java.util.Locale.ROOT).contains("dalvik")) {
            importStatus = "Android picker not connected";
            return;
        }
        importing = true;
        importStatus = "Selecting file...";
        try {
            DesktopOverlayPicker.choose().thenAcceptAsync(path -> {
                try {
                    if (path != null) {
                        try (var in = Files.newInputStream(path)) {
                            store.importFile(in, path.getFileName().toString());
                        }
                        importStatus = "Overlay imported";
                    } else importStatus = "";
                } catch (IOException | RuntimeException e) { importStatus = "Import failed"; }
                finally { importing = false; }
            }).exceptionally(e -> { importStatus = "File picker unavailable"; importing = false; return null; });
        } catch (LinkageError | RuntimeException e) {
            importing = false; importStatus = "File picker unavailable";
        }
    }

    public static int render(Ui ui, int x, int y, int w) {
        init();
        y = ui.section("Custom Overlay", x, y, w);
        if (store == null) {
            ui.text(error, x + 4, y + 4, Ui.ERROR);
            return y + 24;
        }
        if (ui.button("overlay:add", x, y, w, 22, importing ? "Importing..." : "Import PNG / JPG / MP4", true)) choose();
        y += 27;
        if (!importStatus.isEmpty()) {
            ui.text(ui.fit(importStatus, w - 8), x + 4, y, Ui.DIM);
            y += 16;
        }
        for (OverlayStore.Overlay item : store.entries()) {
            String id = "overlay:" + item.id;
            ui.card(x, y, w, 47, 9, item.enabled);
            ui.text(ui.fit(item.name, w - 45), x + 6, y + 5, Ui.TEXT);
            boolean enabled = ui.toggle(id + ":enabled", x + w - 34, y + 4, item.enabled);
            if (enabled != item.enabled) { item.enabled = enabled; save(); }
            ui.text(store.available(item) ? "Managed asset" : "Missing asset", x + 6, y + 20, Ui.DIM);
            y += 50;
            int bw = Math.max(1, (w - 9) / 4);
            if (ui.button(id + ":rename", x, y, bw, 20, "Rename", false)) editing = item.id;
            if (ui.button(id + ":copy", x + bw + 3, y, bw, 20, "Copy", false)) {
                try { store.duplicate(item); } catch (IOException e) { importStatus = "Duplicate failed"; }
            }
            if (ui.button(id + ":delete", x + 2 * (bw + 3), y, bw, 20, "Delete", false)) {
                // Deletion is handled after the current snapshot was taken.
                try { store.remove(item); } catch (IOException e) { importStatus = "Delete failed"; }
            }
            boolean locked = ui.toggle(id + ":lock", x + 3 * (bw + 3), y + 2, item.locked);
            if (locked != item.locked) { item.locked = locked; save(); }
            y += 25;
            if (editing.equals(item.id)) {
                StringBuilder name = ui.textField(id + ":name", x, y, w, 20, item.name);
                y += 23;
                if (ui.button(id + ":save", x, y, w, 20, "Save name", true)) {
                    if (name != null && !name.toString().isBlank()) { item.name = name.toString().trim(); save(); }
                    editing = "";
                }
                y += 24;
            }
        }
        return y;
    }
    private static void save() {
        try { store.save(); } catch (IOException e) { importStatus = "Save failed"; }
    }
}
