package dev.nebula.client.overlay;

import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.render.Draw;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/** Penjelajah file sederhana yang bisa dipakai di HP maupun desktop. */
final class OverlayBrowserScreen extends Screen {
    private record Entry(Path path, String name, boolean folder) {}

    private static Path lastFolder;

    private final Screen parent;
    private final Ui ui = new Ui();
    private final Map<String, Path> shortcuts = new LinkedHashMap<>();
    private final List<Entry> entries = new ArrayList<>();
    private Path folder;
    private String error = "";
    private int generation;
    private long lastNanos = System.nanoTime();

    OverlayBrowserScreen(Screen parent) {
        super(Component.literal("Pilih File Overlay"));
        this.parent = parent;
        boolean android = OverlayFiles.android();
        Path home = android ? Path.of("/storage/emulated/0") : Path.of(System.getProperty("user.home", "."));
        shortcut(android ? "Memori HP" : "Home", home);
        shortcut("Download", home.resolve("Download"));
        shortcut("Download", home.resolve("Downloads"));
        shortcut("Gambar", home.resolve("Pictures"));
        shortcut("Kamera", home.resolve("DCIM"));
        shortcut("Video", home.resolve("Movies"));
        shortcut("Video", home.resolve("Videos"));
        shortcut("Folder game", FabricLoader.getInstance().getGameDir().toAbsolutePath());
        Path start = lastFolder != null && Files.isDirectory(lastFolder) ? lastFolder
                : shortcuts.getOrDefault("Download", shortcuts.getOrDefault("Folder game", home));
        open(start);
    }

    private void shortcut(String label, Path path) {
        if (Files.isDirectory(path)) shortcuts.putIfAbsent(label, path);
    }

    private void open(Path next) {
        folder = next.toAbsolutePath();
        lastFolder = folder;
        generation++;
        entries.clear();
        error = "";
        try (Stream<Path> list = Files.list(folder)) {
            list.map(p -> new Entry(p, String.valueOf(p.getFileName()), Files.isDirectory(p)))
                    .filter(e -> !e.name().startsWith("."))
                    .filter(e -> e.folder() || OverlayImporter.supported(e.name()))
                    .sorted(Comparator.comparing((Entry e) -> !e.folder())
                            .thenComparing(Entry::name, String.CASE_INSENSITIVE_ORDER))
                    .limit(400)
                    .forEach(entries::add);
            if (entries.isEmpty()) error = "Tidak ada folder atau file PNG/JPG/MP4 di sini";
        } catch (Exception failure) {
            error = "Folder tidak bisa dibuka. Cek izin penyimpanan launcher";
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        long now = System.nanoTime();
        float dt = (now - lastNanos) / 1_000_000_000f;
        lastNanos = now;
        Draw.alpha = 1f;
        g.fill(0, 0, width, height, 0x99080510);
        ui.begin(g, mouseX, mouseY, System.currentTimeMillis(), dt);
        ui.inputEnabled = true;

        ui.panel(8, 8, width - 16, height - 16, 10);
        ui.text("Pilih File", 18, 16, Ui.TEXT);
        if (ui.button("fb-close", width - 66, 12, 50, 18, "Batal", false)) {
            ui.end();
            onClose();
            return;
        }

        int sideW = Math.max(72, Math.min(100, width / 5));
        int sideY = ui.beginScroll("fb-side", 18, 36, sideW, height - 52);
        Path jump = null;
        for (Map.Entry<String, Path> shortcut : shortcuts.entrySet()) {
            if (ui.button("fb-go-" + shortcut.getKey(), 18, sideY, sideW - 6, 18, shortcut.getKey(),
                    shortcut.getValue().toAbsolutePath().equals(folder))) jump = shortcut.getValue();
            sideY += 21;
        }
        ui.endScroll("fb-side", 18, 36, sideW, height - 52, sideY);

        int x = 24 + sideW, w = width - x - 18;
        String shown = folder.toString();
        while (shown.length() > 4 && font.width(shown) > w) shown = "..." + shown.substring(Math.min(shown.length(), 7));
        ui.text(ui.fit(shown, w), x, 38, Ui.DIM);
        // id scroll ikut folder supaya setiap folder mulai dari atas
        String scroll = "fb-list-" + generation;
        int cy = ui.beginScroll(scroll, x, 50, w, height - 66);
        Path up = folder.getParent();
        if (up != null) {
            if (ui.button("fb-up", x, cy, w - 6, 18, ".. (naik satu folder)", false)) jump = up;
            cy += 21;
        }
        if (!error.isEmpty()) {
            ui.text(ui.fit(error, w - 6), x, cy + 4, Ui.DIM);
            cy += 18;
        }
        Path chosen = null;
        for (int i = 0; i < entries.size(); i++) {
            Entry entry = entries.get(i);
            String label = entry.folder() ? "[" + entry.name() + "]" : entry.name();
            if (ui.button("fb-" + generation + "-" + i, x, cy, w - 6, 18, ui.fit(label, w - 20), false)) {
                if (entry.folder()) jump = entry.path();
                else chosen = entry.path();
            }
            cy += 21;
        }
        ui.endScroll(scroll, x, 50, w, height - 66, cy);
        ui.end();

        if (chosen != null) {
            OverlayManager.importFile(chosen);
            onClose();
        } else if (jump != null) {
            open(jump);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) ui.press(event.x(), event.y());
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        ui.release();
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        ui.drag(event.x(), event.y());
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        ui.scroll(scrollY);
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_ESCAPE) onClose();
        return true;
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(parent);
    }
}
