package dev.nebula.client.journey;

import dev.nebula.client.ui.menu.SelectMenu;
import dev.nebula.client.ui.render.Draw;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/** Gambar tiap fase urutan masuk dunia. */
public final class JourneyView {
    private static final float WALK_END = 1.4f;
    private static final int[] NEBULA = { 0x8B4DFF, 0xD65BFF, 0x69DFFF, 0xFF7AD8 };

    private JourneyView() {}

    public static void draw(GuiGraphics g, int w, int h) {
        Journey.advance();
        if (Journey.wall() < Journey.INTRO) {
            float p = Journey.wall() / Journey.INTRO;
            // Keep the selection room visible before fading through a shared dark frame.
            float room = 1f - SelectMenu.ease(Math.max(0f, (p - 0.25f) / 0.75f));
            SelectMenu.transition(g, w, h, room, System.currentTimeMillis());
            if (room > 0.02f) {
                int[] box = SelectMenu.playerBox(w, h);
                SelectMenu.renderPlayer(g, box[0], box[1], box[2], box[3], -20f, -1, System.currentTimeMillis());
                astronautGear(g, box[0], box[1], box[2], box[3], Journey.wall(), false);
            }
            g.nextStratum();
            int alpha = Math.round(255 * SelectMenu.ease(p));
            g.fill(0, 0, w, h, alpha << 24 | 0x080515);
            return;
        }
        float t = Journey.time();
        switch (Journey.phase()) {
            case TRAVEL -> {
                JourneyShader.draw(t, Journey.wall());
                if (t < 0.35f) {
                    g.nextStratum();
                    int alpha = Math.round(255 * (1f - SelectMenu.ease(t / 0.35f)));
                    g.fill(0, 0, w, h, alpha << 24 | 0x080515);
                }
                if (t < 3.2f) enterBlackHole(g, w, h, t / 3.2f);
                else rocketTravel(g, w, h, t - 3.2f);
                if (!Journey.worldReady() && t >= Journey.HOLD) waiting(g, w, h);
            }
            case ASSEMBLE -> {
                // World camera handles the landing; do not cover it with a GUI skin.
            }
            case FLYBY -> letterbox(g, w, h, t);
            default -> { }
        }
    }

    /** Karakter berjalan di atas jalur cahaya lalu masuk portal; kakinya selalu menapak. */
    private static void walkIntoPortal(GuiGraphics g, int w, int h, float progress) {
        float move = SelectMenu.ease(progress);
        int[] from = SelectMenu.playerBox(w, h);
        if (w - SelectMenu.panelWidth(w) < 70) from = new int[] { w / 2 - h / 4, h / 5, h / 2, h * 2 / 3 };
        float startX = from[0] + from[2] / 2f, startY = from[1] + from[3] * 0.93f;
        float endX = w / 2f, endY = h * 0.68f;
        float feetX = startX + (endX - startX) * move, feetY = startY + (endY - startY) * move;
        float boxH = from[3] * (1f - 0.72f * move);
        float boxW = from[2] * (1f - 0.72f * move);

        int portal = Math.max(10, h / 7);
        int glow = Math.round(Math.min(1f, progress * 3f) * 255);
        Draw.radial(g, Math.round(endX), Math.round(endY) - portal, portal * 2, 0x8B4DFF, 0.45f * glow / 255f);
        for (int i = 0; i < 3; i++) {
            Draw.ring(g, Math.round(endX), Math.round(endY) - portal, portal - i * 3, glow << 24 | NEBULA[i]);
        }
        // jalur dari kaki karakter sampai portal
        for (int i = 0; i <= 24; i++) {
            float k = i / 24f;
            int x = Math.round(startX + (endX - startX) * k), y = Math.round(startY + (endY - startY) * k);
            int half = Math.max(2, Math.round((from[2] * 0.3f) * (1f - 0.72f * k)));
            g.fill(x - half, y, x + half, y + 2, (int) (150 * (1f - progress)) << 24 | NEBULA[i % 2 * 2]);
        }
        if (progress > 0.96f) return;
        SelectMenu.setWalk(1f);
        SelectMenu.renderPlayer(g, Math.round(feetX - boxW / 2f), Math.round(feetY - boxH * 0.93f),
                Math.max(1, Math.round(boxW)), Math.max(1, Math.round(boxH)),
                -20f + 200f * SelectMenu.ease(progress * 1.5f), -1, System.currentTimeMillis());
        SelectMenu.setWalk(0f);
    }

    private static void enterBlackHole(GuiGraphics g, int w, int h, float p) {
        // Full 3D skin spirals into the singularity, then emerges on the other side.
        float q = Math.max(0f, Math.min(1f, p));
        boolean exit = q >= 0.62f;
        float k = exit ? SelectMenu.ease((q - 0.62f) / 0.38f) : SelectMenu.ease(q / 0.62f);
        float size = exit ? 0.12f + 0.88f * k : 1f - 0.88f * k;
        float angle = q * 10f;
        int bh = Math.max(1, Math.round(h * 0.64f * size));
        int bw = Math.max(1, Math.round(bh * 0.65f));
        float cx = w * 0.5f + (float)Math.sin(angle) * h * 0.10f * (1f - size);
        float cy = h * 0.53f + (float)Math.cos(angle) * h * 0.07f * (1f - size);
        int radius = Math.max(8, Math.round(h * 0.13f));
        Draw.radial(g, w / 2, Math.round(h * 0.53f), radius * 2, 0x9C42FF, 0.45f);
        for (int i = 0; i < 5; i++) {
            Draw.ring(g, w / 2, Math.round(h * 0.53f), radius + i * 3,
                    0xCC000000 | NEBULA[i % NEBULA.length]);
        }
        g.nextStratum();
        SelectMenu.setWalk(0.35f);
        try {
            // Recoil on emergence, then stabilize before dimensional flight.
            float recoil = exit ? (float)Math.sin(Math.PI * k) : 0f;
            float roll = exit ? 0.32f * recoil : -0.12f * k;
            float pitch = exit ? -0.28f * recoil : 0.18f * k;
            SelectMenu.renderPlayer(g, Math.round(cx - bw / 2f), Math.round(cy - bh / 2f),
                    bw, bh, -20f + 170f * SelectMenu.ease(q), -1, System.currentTimeMillis(),
                    0.15f + 0.85f * q + 0.35f * recoil, 0.55f * q - 0.2f * recoil,
                    0.25f * q + 0.15f * recoil, pitch, roll);
            astronautGear(g, Math.round(cx - bw / 2f), Math.round(cy - bh / 2f), bw, bh, Journey.wall());
        } finally { SelectMenu.setWalk(0f); }
    }

    /** Terbang menembus lorong dimensi; model pemain tetap dirender sebagai skin 3D. */
    private static void rocketTravel(GuiGraphics g, int w, int h, float t) {
        float p = SelectMenu.ease(Math.min(1f, t / 5.5f));
        float pulse = (float) Math.sin(Journey.wall() * 5.0);
        int cx = Math.round(w * 0.5f + pulse * h * 0.012f);
        int cy = Math.round(h * (0.53f - 0.035f * p));
        int bh = Math.round(h * (0.64f - 0.18f * p));
        int bw = Math.round(bh * 0.65f);
        // Garis kecepatan dan cincin dimensi bergerak menuju kamera.
        for (int i = 0; i < 32; i++) {
            double a = i * 2.39996;
            float k = (float) ((Journey.wall() * 0.35 + i * 0.137) % 1.0);
            float radius = (0.15f + k * k * 0.7f) * h;
            int x = cx + (int) (Math.cos(a) * radius * 1.6);
            int y = cy + (int) (Math.sin(a) * radius);
            int dx = (int) (Math.cos(a) * k * 15);
            int dy = (int) (Math.sin(a) * k * 9);
            g.fill(Math.min(x, x + dx), Math.min(y, y + dy),
                    Math.max(x, x + dx) + 1, Math.max(y, y + dy) + 1,
                    0xAA000000 | NEBULA[i % NEBULA.length]);
        }
        g.nextStratum();
        SelectMenu.renderPlayer(g, cx - bw / 2, cy - bh / 2, bw, bh,
                165f + 12f * pulse, -1, System.currentTimeMillis(),
                0.55f + 0.12f * pulse, 0.8f, 0.22f);
        astronautGear(g, cx - bw / 2, cy - bh / 2, bw, bh, Journey.wall());
    }

    /** Aksen helm dan exhaust jetpack pada tampilan sinematik. */
    private static void astronautGear(GuiGraphics g, int x, int y, int w, int h, float t) {
        astronautGear(g, x, y, w, h, t, true);
    }

    private static void astronautGear(GuiGraphics g, int x, int y, int w, int h, float t, boolean ignition) {
        if (w < 12 || h < 24) return;
        int cx = x + w / 2;
        int head = Math.max(2, Math.round(h * 0.19f));
        int top = y + Math.round(h * 0.08f);
        int half = Math.max(2, head / 2);
        // Bingkai helm dan visor transparan, tidak menutupi seluruh wajah.
        g.fill(cx - half - 2, top - 2, cx + half + 2, top, 0xFFD6D2F5);
        g.fill(cx - half - 2, top, cx - half, top + head, 0xFF9E8ACF);
        g.fill(cx + half, top, cx + half + 2, top + head, 0xFF9E8ACF);
        g.fill(cx - half - 2, top + head, cx + half + 2, top + head + 2, 0xFFB6A6E8);
        g.fill(cx - half, top + head / 4, cx + half, top + head / 2, 0x703E8BC9);
        int jetY = y + Math.round(h * 0.62f);
        int jetX = Math.max(3, Math.round(w * 0.28f));
        // Tali dan panel jetpack terlihat sejak transisi menu, sebelum tersedot.
        int shoulder = y + Math.round(h * 0.29f);
        int strapEnd = y + Math.round(h * 0.57f);
        int strap = Math.max(1, Math.round(w * 0.035f));
        for (int side = -1; side <= 1; side += 2) {
            int j = cx + side * jetX;
            g.fill(j - strap, shoulder, j + strap, strapEnd, 0xFF49336C);
            g.fill(j - strap, shoulder, j, strapEnd, 0xFFB5A5E4);
            g.fill(j - strap, jetY - strap, j + strap + 1, jetY + strap, 0xFF65518C);
        }
        if (!ignition) return;
        int flame = Math.max(3, Math.round(h * (0.18f + 0.035f * (float)Math.sin(t * 25f))));
        for (int side = -1; side <= 1; side += 2) {
            int j = cx + side * jetX;
            Draw.radial(g, j, jetY, Math.max(3, flame / 2), 0x9C42FF, 0.55f);
            g.fill(j - 2, jetY, j + 3, jetY + flame / 2, 0xDD9C42FF);
            g.fill(j - 1, jetY, j + 2, jetY + flame, 0xAA69DFFF);
            g.fill(j, jetY, j + 1, jetY + flame / 2, 0xFFE9F9FF);
        }
    }

    private static void waiting(GuiGraphics g, int w, int h) {
        int dots = (int) (Journey.wall() * 2) % 4;
        g.drawCenteredString(Minecraft.getInstance().font, "Mendekati planet" + "...".substring(0, dots),
                w / 2, h - 28, 0xFFE4DBFF);
    }

    // skin tampak depan, 16 x 32 piksel: {x, y, lebar, tinggi, u, v}
    private static int[][] parts(boolean slim) {
        int arm = slim ? 3 : 4;
        return new int[][] {
                { 4, 0, 8, 8, 8, 8 }, { 4, 8, 8, 12, 20, 20 },
                { 4 - arm, 8, arm, 12, 44, 20 }, { 12, 8, arm, 12, 36, 52 },
                { 4, 20, 4, 12, 4, 20 }, { 8, 20, 4, 12, 20, 52 },
        };
    }

    // lapisan luar (topi, jaket, lengan, celana) dalam urutan yang sama
    private static final int[][] OUTER = { { 40, 8 }, { 20, 36 }, { 44, 36 }, { 52, 52 }, { 4, 36 }, { 4, 52 } };

    private static float rnd(int i, int salt) {
        double v = Math.sin(i * 127.1 + salt * 311.7) * 43758.5453;
        return (float) (v - Math.floor(v));
    }

    /** Pendaratan sinematik: rem jet, sentuh tanah, lalu berdiri. */
    private static void assemble(GuiGraphics g, int w, int h, float t) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        float descend = SelectMenu.ease(Math.min(1f, t / 1.55f));
        float impact = Math.max(0f, 1f - Math.abs(t - 1.55f) / 0.45f);
        float recover = SelectMenu.ease(Math.max(0f, Math.min(1f, (t - 1.65f) / 1.1f)));
        int bh = Math.max(1, Math.round(h * 0.64f));
        int bw = Math.max(1, Math.round(bh * 0.65f));
        int x = w / 2 - bw / 2;
        int ground = Math.round(h * 0.84f);
        int y = ground - bh - Math.round(h * 0.22f * (1f - descend))
                + Math.round(h * 0.035f * impact);
        int ring = Math.max(5, Math.round(h * (0.08f + 0.14f * impact)));
        Draw.radial(g, w / 2, ground, ring, 0x9C42FF, 0.35f * impact);
        for (int i = 0; i < 24; i++) {
            double a = i * Math.PI / 12;
            int bx = w / 2 + (int)(Math.cos(a) * ring);
            int by = ground + (int)(Math.sin(a) * ring * 0.22);
            if (impact > 0f) g.fill(bx, by, bx + 2, by + 2,
                    ((int)(180 * impact) << 24) | NEBULA[i % NEBULA.length]);
        }
        g.nextStratum();
        SelectMenu.renderPlayer(g, x, y, bw, bh, 165f - 185f * recover,
                -1, System.currentTimeMillis(), 0.45f * (1f - recover),
                0.65f * (1f - recover), 0.5f * impact);
        astronautGear(g, x, y, bw, bh, Journey.wall(), t < 1.5f);
        g.nextStratum();
        for (int i = 0; i < 60; i++) {
            float k = Math.max(0f, 1f - Math.abs(t - 1.55f) / 0.65f);
            if (k <= 0f) break;
            double a = i * 2.39996;
            float radius = h * (1f - k) * (0.1f + rnd(i, 3) * 0.25f);
            int bx = w / 2 + (int)(Math.cos(a) * radius);
            int by = ground + (int)(Math.sin(a) * radius * 0.25) - (int)(k * rnd(i, 4) * 12);
            g.fill(bx, by, bx + 2, by + 2, ((int)(190 * k) << 24) | NEBULA[i % NEBULA.length]);
        }
    }

    private static void letterbox(GuiGraphics g, int w, int h, float t) {
        float open = SelectMenu.ease((Journey.FLYBY_END - t) / 0.6f);
        int bar = Math.round(h * 0.12f * open);
        g.fill(0, 0, w, bar, 0xFF000000);
        g.fill(0, h - bar, w, h, 0xFF000000);
        float flash = 1f - t / 0.6f;
        if (flash > 0f) g.fill(0, 0, w, h, (int) (255 * flash) << 24 | 0xEDE3FF);
    }
}
