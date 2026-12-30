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
    private static String error = "", editing = "", settings = "";
    private static volatile String importStatus = "";
    private static volatile boolean importing;
    private static boolean attempted;
    private static String pendingDelete = "";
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
            if (ui.button(id + ":rename", x, y, bw, 20, "Rename", false)) {
                editing = item.id;
                StringBuilder buffer = ui.textBuffer(id + ":name");
                buffer.setLength(0);
                buffer.append(item.name);
            }
            if (ui.button(id + ":copy", x + bw + 3, y, bw, 20, "Copy", false)) {
                try { store.duplicate(item); } catch (IOException e) { importStatus = "Duplicate failed"; }
            }
            boolean confirming = pendingDelete.equals(item.id);
            if (ui.button(id + ":delete", x + 2 * (bw + 3), y, bw, 20, confirming ? "Confirm" : "Delete", confirming)) {
                if (!confirming) {
                    pendingDelete = item.id;
                    importStatus = "Press Confirm to delete this overlay";
                } else {
                    pendingDelete = "";
                    try { store.remove(item); importStatus = "Overlay deleted"; }
                    catch (IOException e) { importStatus = "Delete failed"; }
                    continue;
                }
            }
            if (confirming && ui.button(id + ":cancel-delete", x, y + 22, bw, 18, "Cancel", false)) {
                pendingDelete = "";
                importStatus = "";
            }
            boolean locked = ui.toggle(id + ":lock", x + 3 * (bw + 3), y + 2, item.locked);
            if (locked != item.locked) { item.locked = locked; save(); }
            y += confirming ? 45 : 25;
            if (ui.button(id + ":settings", x, y, w, 20, settings.equals(item.id) ? "Close settings" : "Overlay settings", false)) {
                settings = settings.equals(item.id) ? "" : item.id;
            }
            y += 24;
            if (settings.equals(item.id)) {
                boolean chroma = ui.toggle(id + ":chroma", x + w - 34, y, item.chroma);
                ui.text("Chroma key", x + 6, y + 4, Ui.TEXT);
                if (chroma != item.chroma) { item.chroma = chroma; save(); }
                y += 25;
                if (item.chroma) {
                    int bwKey = Math.max(1, (w - 6) / 3);
                    if (ui.button(id + ":green", x, y, bwKey, 20, "Green", item.keyRgb == 0x00FF00)) { item.keyRgb = 0x00FF00; save(); }
                    if (ui.button(id + ":blue", x + bwKey + 3, y, bwKey, 20, "Blue", item.keyRgb == 0x0000FF)) { item.keyRgb = 0x0000FF; save(); }
                    if (ui.button(id + ":red", x + 2 * (bwKey + 3), y, bwKey, 20, "Red", item.keyRgb == 0xFF0000)) { item.keyRgb = 0xFF0000; save(); }
                    y += 24;
                    y = settingSlider(ui, id + ":similarity", "Similarity", x, y, w, item.similarity, v -> item.similarity = v);
                    y = settingSlider(ui, id + ":smoothness", "Smoothness", x, y, w, item.smoothness, v -> item.smoothness = v);
                    y = settingSlider(ui, id + ":spill", "Spill", x, y, w, item.spill, v -> item.spill = v);
                    y = settingSlider(ui, id + ":feather", "Feather", x, y, w, item.feather, v -> item.feather = v);
                }
                // Normalized placement is shared with the overlay asset metadata.
                // Lock prevents accidental layout changes, but does not block playback settings.
                if (!item.locked) {
                    y = ui.section("Placement", x, y, w);
                    y = settingSlider(ui, id + ":x", "Horizontal position", x, y, w, item.x, v -> item.x = v);
                    y = settingSlider(ui, id + ":y", "Vertical position", x, y, w, item.y, v -> item.y = v);
                    y = settingSlider(ui, id + ":width", "Width", x, y, w, item.width, v -> item.width = Math.max(.01f, v));
                    y = settingSlider(ui, id + ":height", "Height", x, y, w, item.height, v -> item.height = Math.max(.01f, v));
                    if (ui.button(id + ":reset-placement", x, y, w, 20, "Reset placement", false)) {
                        item.x = .1f; item.y = .7f; item.width = .4f; item.height = .225f; save();
                    }
                    y += 24;
                }
                y = settingSlider(ui, id + ":opacity", "Opacity", x, y, w, item.opacity, v -> item.opacity = v);
                boolean loop = ui.toggle(id + ":loop", x + w - 34, y, item.loop);
                ui.text("Loop", x + 6, y + 4, Ui.TEXT);
                if (loop != item.loop) { item.loop = loop; save(); }
                y += 25;
                boolean autoplay = ui.toggle(id + ":autoplay", x + w - 34, y, item.autoplay);
                ui.text("Autoplay", x + 6, y + 4, Ui.TEXT);
                if (autoplay != item.autoplay) { item.autoplay = autoplay; save(); }
                y += 25;
                boolean muted = ui.toggle(id + ":mute", x + w - 34, y, item.muted);
                ui.text("Mute", x + 6, y + 4, Ui.TEXT);
                if (muted != item.muted) { item.muted = muted; save(); }
                y += 25;
                y = settingSlider(ui, id + ":volume", "Volume", x, y, w, item.volume, v -> item.volume = v);
                int speed = Math.round(item.speed * 100);
                ui.text("Speed " + speed + "%", x + 6, y + 2, Ui.TEXT);
                int nextSpeed = ui.slider(id + ":speed", x, y + 13, w, speed, 25, 200);
                if (nextSpeed != speed) { item.speed = nextSpeed / 100f; save(); }
                y += 35;
                int half = Math.max(1, (w - 3) / 2);
                if (ui.button(id + ":back", x, y, half, 20, "Send back", false)) {
                    try { store.reorder(item, false); } catch (IOException e) { importStatus = "Reorder failed"; }
                }
                if (ui.button(id + ":front", x + half + 3, y, half, 20, "Bring front", false)) {
                    try { store.reorder(item, true); } catch (IOException e) { importStatus = "Reorder failed"; }
                }
                y += 24;
            }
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
    private static int settingSlider(Ui ui, String id, String label, int x, int y, int w,
                                     float value, java.util.function.Consumer<Float> setter) {
        int percent = Math.round(value * 100);
        ui.text(label + " " + percent + "%", x + 6, y + 2, Ui.TEXT);
        int next = ui.slider(id, x, y + 13, w, percent, 0, 100);
        if (next != percent) { setter.accept(next / 100f); save(); }
        return y + 35;
    }
    private static void save() {
        try { store.save(); } catch (IOException e) { importStatus = "Save failed"; }
    }
}
