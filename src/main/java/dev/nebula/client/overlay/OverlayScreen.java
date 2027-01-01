package dev.nebula.client.overlay;

import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.render.Draw;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/** Daftar overlay, import file, dan pengaturan chroma key serta pemutaran. */
final class OverlayScreen extends Screen {
    private final Screen parent;
    private final Ui ui = new Ui();
    private final List<Path> files = new ArrayList<>();
    private String selected;
    private long lastNanos = System.nanoTime();
    private long lastScan;
    private int knownCount = OverlayManager.store().items().size();

    OverlayScreen(Screen parent) {
        super(Component.literal("Custom Overlay"));
        this.parent = parent;
    }

    private static Path importDir() {
        return net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir()
                .resolve("nebula").resolve("overlays").resolve("import");
    }

    private void scan() {
        if (System.currentTimeMillis() - lastScan < 1500) return;
        lastScan = System.currentTimeMillis();
        files.clear();
        try {
            Files.createDirectories(importDir());
            try (Stream<Path> list = Files.list(importDir())) {
                list.filter(p -> Files.isRegularFile(p) && OverlayImporter.supported(p.getFileName().toString()))
                        .sorted().limit(50).forEach(files::add);
            }
        } catch (IOException error) {
            OverlayImporter.report("Folder import tidak bisa dibaca");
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
        scan();
        // overlay yang baru selesai diimpor langsung dipilih
        var all = OverlayManager.store().items();
        if (all.size() > knownCount) selected = all.get(all.size() - 1).id;
        knownCount = all.size();
        long now = System.nanoTime();
        float dt = (now - lastNanos) / 1_000_000_000f;
        lastNanos = now;
        Draw.alpha = 1f;
        g.fill(0, 0, width, height, 0x99080510);
        ui.begin(g, mouseX, mouseY, System.currentTimeMillis(), dt);
        ui.inputEnabled = true;

        ui.panel(8, 8, width - 16, height - 16, 10);
        ui.text("Custom Overlay", 18, 16, Ui.TEXT);
        if (ui.button("ov-close", width - 62, 12, 46, 18, "OK", true)) {
            ui.end();
            onClose();
            return;
        }

        int listW = Math.max(110, Math.min(170, width / 3));
        renderList(18, 36, listW, height - 52);
        OverlayItem item = selected == null ? null : OverlayManager.store().find(selected);
        int x = 26 + listW, w = width - x - 18;
        if (item == null) {
            ui.text(ui.fit("Tekan \"Pilih file\" untuk menambah PNG/JPG/MP4,", w), x, 40, Ui.DIM);
            ui.text(ui.fit("atau pilih overlay di daftar kiri.", w), x, 52, Ui.DIM);
        } else {
            renderSettings(g, item, x, 36, w, height - 52);
        }
        ui.end();
    }

    private void renderList(int x, int y, int w, int h) {
        int cy = ui.beginScroll("ov-list", x, y, w, h);
        for (OverlayItem item : new ArrayList<>(OverlayManager.store().items())) {
            String label = (item.enabled ? "" : "(mati) ") + item.name;
            if (ui.button("ov-item-" + item.id, x, cy, w - 6, 18, label, item.id.equals(selected))) selected = item.id;
            cy += 21;
        }
        if (!OverlayImporter.running()) {
            if (ui.button("ov-pick", x, cy, w - 6, 18, OverlayFiles.busy() ? "Memilih..." : "+ Pilih file", true)) {
                OverlayFiles.pick(this);
            }
            cy += 21;
        }
        if (!OverlayWebPicker.url().isEmpty()) {
            ui.text(ui.fit("Pilih file di browser.", w - 6), x, cy, Ui.DIM);
            ui.text(ui.fit("Kalau gak kebuka,", w - 6), x, cy + 11, Ui.DIM);
            ui.text(ui.fit("tempel link (sudah disalin).", w - 6), x, cy + 22, Ui.DIM);
            cy += 34;
        }
        cy += 6;
        String status = OverlayImporter.status();
        if (OverlayImporter.running()) status += " " + Math.round(OverlayImporter.progress() * 100) + "%";
        ui.text(ui.fit(status.isEmpty() ? (files.isEmpty() ? "" : "Dari folder import:") : status, w - 6), x, cy, Ui.DIM);
        cy += 13;
        if (OverlayImporter.running()) {
            if (ui.button("ov-cancel", x, cy, w - 6, 18, "Batalkan", false)) OverlayImporter.cancel();
            cy += 21;
        } else {
            for (Path file : files) {
                String name = file.getFileName().toString();
                if (ui.button("ov-file-" + name, x, cy, w - 6, 18, "+ " + name, false)) OverlayManager.importFile(file);
                cy += 21;
            }
        }
        ui.endScroll("ov-list", x, y, w, h, cy);
    }

    private void renderSettings(GuiGraphics g, OverlayItem item, int x, int y, int w, int h) {
        OverlayItem before = item.copy();
        int cy = ui.beginScroll("ov-set", x, y, w, h);
        int inner = w - 8;

        // pratinjau; klik pada gambar mengambil warna chroma key
        int ph = Math.min(90, Math.max(40, h / 2));
        int pw = Math.max(1, Math.round(ph * item.mediaWidth / (float) item.mediaHeight));
        if (pw > inner) {
            pw = inner;
            ph = Math.max(1, Math.round(pw * item.mediaHeight / (float) item.mediaWidth));
        }
        Draw.outline(g, x, cy, pw, ph, 0, 0x60FFFFFF);
        OverlayManager.draw(g, item, x, cy, pw, ph);
        if (item.chroma && ui.rawClick(x, cy, pw, ph)) {
            int color = OverlayManager.sourceColor(item, (ui.clickX() - x) / pw, (ui.clickY() - cy) / ph);
            if (color >= 0) item.keyColor = color;
        }
        cy += ph + 6;
        String error = OverlayManager.error(item);
        if (error != null) {
            ui.text(ui.fit(error, inner), x, cy, Ui.ERROR);
            cy += 13;
        }

        int third = (inner - 8) / 3;
        if (ui.button("ov-on", x, cy, third, 18, item.enabled ? "Aktif" : "Mati", item.enabled)) item.enabled = !item.enabled;
        if (ui.button("ov-copy", x + third + 4, cy, third, 18, "Duplikat", false)) {
            OverlayManager.later(() -> {
                OverlayManager.store().duplicate(item);
                OverlayManager.changed();
            });
        }
        if (ui.button("ov-del", x + 2 * (third + 4), cy, third, 18, "Hapus", false)) {
            selected = null;
            OverlayManager.later(() -> OverlayManager.delete(item));
        }
        cy += 24;
        if (item.enabled) {
            if (ui.button("ov-place", x, cy, inner, 18, "Geser / ubah ukuran", true)) {
                String id = item.id;
                OverlayManager.later(() -> Minecraft.getInstance().setScreen(new OverlayPlaceScreen(this, id)));
            }
            cy += 24;
        }

        item.opacity = percent("Opasitas", "ov-op", x, cy, inner, item.opacity, 5, 100);
        cy += 20;
        item.width = percent("Lebar", "ov-w", x, cy, inner, item.width, 3, 150);
        cy += 20;
        item.x = percent("Posisi X", "ov-x", x, cy, inner, item.x, 0, 98);
        cy += 20;
        item.y = percent("Posisi Y", "ov-y", x, cy, inner, item.y, 0, 98);
        cy += 24;

        item.chroma = check("Chroma key (ketuk gambar untuk ambil warna)", "ov-ck", x, cy, inner, item.chroma);
        cy += 22;
        if (item.chroma) {
            if (ui.button("ov-green", x, cy, third, 18, "Hijau", item.keyColor == 0x00FF00)) item.keyColor = 0x00FF00;
            if (ui.button("ov-blue", x + third + 4, cy, third, 18, "Biru", item.keyColor == 0x0000FF)) item.keyColor = 0x0000FF;
            if (ui.button("ov-pink", x + 2 * (third + 4), cy, third, 18, "Magenta", item.keyColor == 0xFF00FF)) item.keyColor = 0xFF00FF;
            cy += 22;
            item.similarity = percent("Toleransi", "ov-sim", x, cy, inner, item.similarity, 0, 100);
            cy += 20;
            item.smoothness = percent("Kehalusan", "ov-smooth", x, cy, inner, item.smoothness, 0, 100);
            cy += 20;
            item.spill = percent("Buang pantulan", "ov-spill", x, cy, inner, item.spill, 0, 100);
            cy += 20;
            ui.text("Feather " + item.feather, x, cy + 4, Ui.TEXT);
            item.feather = ui.slider("ov-feather", x + inner / 2, cy, inner / 2 - 6, item.feather, 0, 4);
            cy += 24;
        }

        if (item.video) {
            boolean playing = OverlayManager.state(item) == OverlayManager.PLAYING;
            if (ui.button("ov-play", x, cy, third, 18, playing ? "Jeda" : "Putar", true)) {
                if (playing) OverlayManager.pause(item);
                else OverlayManager.play(item);
            }
            if (ui.button("ov-stop", x + third + 4, cy, third, 18, "Stop", false)) OverlayManager.stop(item);
            if (ui.button("ov-restart", x + 2 * (third + 4), cy, third, 18, "Ulang", false)) OverlayManager.restart(item);
            cy += 24;
            item.loop = check("Loop", "ov-loop", x, cy, inner, item.loop);
            cy += 20;
            item.autoPlay = check("Putar otomatis", "ov-auto", x, cy, inner, item.autoPlay);
            cy += 20;
            item.speed = percent("Kecepatan", "ov-speed", x, cy, inner, item.speed, 25, 200);
            cy += 20;
            if (item.hasAudio) {
                item.muted = check("Bisukan", "ov-mute", x, cy, inner, item.muted);
                cy += 20;
                item.volume = percent("Volume", "ov-vol", x, cy, inner, item.volume, 0, 100);
                cy += 20;
            }
        }
        ui.endScroll("ov-set", x, y, w, h, cy);
        if (changed(before, item)) OverlayManager.changed();
    }

    private float percent(String label, String id, int x, int y, int w, float value, int min, int max) {
        int current = Math.round(value * 100);
        ui.text(label + " " + current + "%", x, y + 4, Ui.TEXT);
        int next = ui.slider(id, x + w / 2, y, w / 2 - 6, Math.max(min, Math.min(max, current)), min, max);
        return next == Math.max(min, Math.min(max, current)) ? value : next / 100f;
    }

    private boolean check(String label, String id, int x, int y, int w, boolean value) {
        ui.text(ui.fit(label, w - 40), x, y + 4, Ui.TEXT);
        return ui.toggle(id, x + w - 32, y, value);
    }

    private static boolean changed(OverlayItem a, OverlayItem b) {
        return a.enabled != b.enabled || a.opacity != b.opacity || a.width != b.width || a.x != b.x || a.y != b.y
                || a.chroma != b.chroma || a.keyColor != b.keyColor || a.similarity != b.similarity
                || a.smoothness != b.smoothness || a.spill != b.spill || a.feather != b.feather || a.loop != b.loop
                || a.autoPlay != b.autoPlay || a.speed != b.speed || a.muted != b.muted || a.volume != b.volume;
    }

    public void onFilesDrop(List<Path> dropped) {
        for (Path file : dropped) {
            if (OverlayImporter.supported(file.getFileName().toString())) {
                OverlayManager.importFile(file);
                return;
            }
        }
        OverlayImporter.report("Format harus PNG, JPG, atau MP4");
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
