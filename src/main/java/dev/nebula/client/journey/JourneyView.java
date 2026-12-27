package dev.nebula.client.journey;

import dev.nebula.client.config.NebulaConfig;
import net.minecraft.client.gui.GuiGraphics;

/** Gambar tiap fase urutan masuk dunia, dan layar tunggu pengganti loading bawaan. */
public final class JourneyView {
    private JourneyView() {}

    public static boolean replacesLoading() {
        return NebulaConfig.get().animations && !JourneyShader.broken();
    }

    /** true selama layar bawaan (teks dan tombol) harus disembunyikan. */
    public static boolean hidesContent() {
        // koneksi yang macet tetap bisa dibatalkan: tombol bawaan muncul lagi setelah 25 detik
        return replacesLoading() && (!Journey.running() || Journey.wall() < 25f);
    }

    /** Layar tunggu di luar perjalanan (menyimpan dunia, pindah dimensi): terbang dengan jetpack. */
    public static void loading() {
        JourneyShader.draw(JourneyShader.ENTER, 8.8f + JourneyShader.clock(), JourneyShader.clock(), 0f, null, null);
    }

    public static void draw(GuiGraphics g, int w, int h) {
        if (!Journey.running()) {
            loading();
            return;
        }
        Journey.advance();
        float t = Journey.time(), wall = Journey.wall();
        switch (Journey.phase()) {
            case TRAVEL -> JourneyShader.draw(JourneyShader.ENTER, t, wall, 0f, Journey.startRect(), null);
            case ARRIVE -> JourneyShader.draw(JourneyShader.ARRIVE, t, wall, 0f, null, null);
            case LAND -> {
                float[] camera = Journey.landCamera();
                if (camera != null) JourneyShader.draw(JourneyShader.LAND, t, wall, 0f, null, camera);
                letterbox(g, w, h, t);
            }
            default -> { }
        }
    }

    private static void letterbox(GuiGraphics g, int w, int h, float t) {
        float open = Math.max(0f, Math.min(1f, (Journey.LAND_END - t) / 0.7f));
        int bar = Math.round(h * 0.11f * open * open * (3f - 2f * open));
        g.fill(0, 0, w, bar, 0xFF000000);
        g.fill(0, h - bar, w, h, 0xFF000000);
    }
}
