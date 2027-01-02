package dev.nebula.client.ui.pages;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.perf.Perf;
import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;
import net.minecraft.client.Minecraft;

/** Menu Performance: preset satu tombol, batas gambar, dan pengukur stutter. */
public final class PerformancePage {
    private static boolean dirty;
    private static long lastMeter;
    private static String fpsText = "-", slowText = "-", spikeText = "-", ramText = "-";

    private PerformancePage() {}

    public static void render(Ui ui, UiState st, int x, int y, int w, int h) {
        String id = "scroll:performance";
        int top = ui.beginScroll(id, x, y, w, h);
        int px = x + 4, pw = w - 14;
        int cy = top + 2;
        NebulaConfig cfg = ui.cfg;
        int half = (pw - 4) / 2;

        cy = ui.section("Sekali tekan", px, cy, pw);
        if (ui.button("perf:light", px, cy, half, 24, "Ringan", "Ringan".equals(cfg.performancePreset))) {
            Perf.applyPreset(true);
            st.toast("Mode Ringan dipasang", false);
        }
        if (ui.button("perf:balanced", px + half + 4, cy, half, 24, "Seimbang", "Seimbang".equals(cfg.performancePreset))) {
            Perf.applyPreset(false);
            st.toast("Mode Seimbang dipasang", false);
        }
        cy += 28;
        if (Perf.hasBackup()) {
            if (ui.button("perf:restore", px, cy, pw, 20, "Balikin setelan lama", false)) {
                Perf.restore();
                st.toast("Setelan lama dikembalikan", false);
            }
            cy += 24;
        }
        cy += 4;

        cy = ui.section("Batas gambar", px, cy, pw);
        cy = toggle(ui, "perf:auto", "Otomatis kalau FPS turun", px, cy, pw, cfg.perfAuto, v -> cfg.perfAuto = v);
        cy = slider(ui, "perf:mob", "Jarak gambar mob", px, cy, pw, cfg.perfMobDistance / 8, 0, 16,
                blocks(cfg.perfMobDistance), v -> cfg.perfMobDistance = v == 0 ? 0 : Math.max(2, v) * 8);
        cy = slider(ui, "perf:decor", "Jarak item & armor stand", px, cy, pw, cfg.perfDecorDistance / 8, 0, 16,
                blocks(cfg.perfDecorDistance), v -> cfg.perfDecorDistance = v == 0 ? 0 : Math.max(2, v) * 8);
        cy = slider(ui, "perf:particles", "Partikel baru per tick", px, cy, pw, cfg.perfParticleLimit / 8, 0, 16,
                cfg.perfParticleLimit == 0 ? "Bebas" : cfg.perfParticleLimit + "", v -> cfg.perfParticleLimit = v * 8);
        cy = toggle(ui, "perf:cosmetic", "Cosmetic hemat", px, cy, pw, cfg.perfCosmeticLite, v -> cfg.perfCosmeticLite = v);
        cy = ui.paragraph("Pemain selalu digambar. Hologram server (armor stand) ikut hilang kalau jaraknya dikecilin.",
                px + 2, cy, pw - 4, Ui.dim(0.76f)) + 6;

        cy = ui.section("Pengukur stutter", px, cy, pw);
        meter(ui.now);
        cy = row(ui, px, cy, pw, "FPS rata-rata", fpsText);
        cy = row(ui, px, cy, pw, "Frame paling lambat", slowText);
        cy = row(ui, px, cy, pw, "Patah-patah 1 menit", spikeText);
        cy = row(ui, px, cy, pw, "RAM dipakai", ramText);
        cy = row(ui, px, cy, pw, "Level otomatis", Perf.adaptLevel() + " / 3");
        cy = ui.paragraph("Kalau RAM sering penuh, atur alokasi RAM di launcher. Jangan kebanyakan, Android bisa matiin game.",
                px + 2, cy, pw - 4, Ui.dim(0.76f));
        ui.endScroll(id, x, y, w, h, cy);
    }

    /** Dipanggil NebulaScreen saat slider dilepas. */
    public static void saveVideoOptions() {
        if (!dirty) return;
        dirty = false;
        NebulaConfig.save();
    }

    private static void meter(long now) {
        if (now - lastMeter < 500) return;
        lastMeter = now;
        float average = Perf.averageMs();
        fpsText = average <= 0 ? String.valueOf(Minecraft.getInstance().getFps()) : String.valueOf(Math.round(1000f / average));
        slowText = Math.round(Perf.slowMs()) + " ms";
        spikeText = Perf.spikesLastMinute() + " kali";
        Runtime rt = Runtime.getRuntime();
        ramText = (rt.totalMemory() - rt.freeMemory()) / 1_048_576L + " / " + rt.maxMemory() / 1_048_576L + " MB";
    }

    private static String blocks(int value) {
        return value == 0 ? "Bebas" : value + " blok";
    }

    private interface IntSink { void accept(int value); }
    private interface BoolSink { void accept(boolean value); }

    private static int toggle(Ui ui, String id, String label, int x, int y, int w, boolean value, BoolSink sink) {
        ui.text(ui.fit(label, w - 40), x + 3, y + 2, Ui.TEXT);
        boolean next = ui.toggle(id, x + w - 28, y, value);
        if (next != value) {
            sink.accept(next);
            NebulaConfig.save();
        }
        return y + 22;
    }

    private static int slider(Ui ui, String id, String label, int x, int y, int w,
                              int value, int min, int max, String shown, IntSink sink) {
        ui.text(label, x + 3, y + 1, Ui.TEXT);
        int next = ui.slider(id, x + 4, y + 15, w - 58, value, min, max);
        ui.textRight(shown, x + w - 3, y + 16, Ui.DIM);
        if (next != value) {
            sink.accept(next);
            dirty = true;
        }
        return y + 31;
    }

    private static int row(Ui ui, int x, int y, int w, String label, String value) {
        ui.text(label, x + 3, y, Ui.DIM);
        ui.textRight(value, x + w - 3, y, Ui.TEXT);
        return y + ui.th() + 6;
    }
}
