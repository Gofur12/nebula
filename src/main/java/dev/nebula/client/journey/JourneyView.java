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
                assemble(g, w, h, t);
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
            SelectMenu.renderPlayer(g, Math.round(cx - bw / 2f), Math.round(cy - bh / 2f),
                    bw, bh, -20f + q * 720f, -1, System.currentTimeMillis());
            if (exit) astronautGear(g, Math.round(cx - bw / 2f), Math.round(cy - bh / 2f), bw, bh, q);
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
                -20f + 12f * pulse, -1, System.currentTimeMillis());
        astronautGear(g, cx - bw / 2, cy - bh / 2, bw, bh, Journey.wall());
    }

    /** Aksen helm dan exhaust jetpack pada tampilan sinematik. */
    private static void astronautGear(GuiGraphics g, int x, int y, int w, int h, float t) {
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

    /** Blok-blok nebula berputar turun dan menyusun skin pemain dari kaki ke kepala. */
    private static void assemble(GuiGraphics g, int w, int h, float t) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        var skin = mc.player.getSkin();
        Identifier texture = skin.body().texturePath();
        boolean slim = skin.model() == net.minecraft.world.entity.player.PlayerModelType.SLIM;
        int px = Math.max(2, Math.round(h * 0.68f / 32f)), side = Math.max(1, px / 3);
        int left = w / 2 - px * 8, top = h / 2 - px * 16;
        int floor = top + px * 32;

        // cincin orbit di lantai supaya karakter punya pijakan
        float appear = Math.min(1f, t * 2f);
        Draw.radial(g, w / 2, floor, px * 14, 0x8B4DFF, 0.35f * appear);
        for (int ring = 0; ring < 2; ring++) {
            for (int i = 0; i < 72; i++) {
                double a = i * Math.PI / 36 + Journey.wall() * (ring == 0 ? 0.9 : -0.6);
                int x = w / 2 + (int) (Math.cos(a) * px * (11 + ring * 5));
                int y = floor + (int) (Math.sin(a) * px * (2.2 + ring));
                g.fill(x, y, x + 2, y + 1, (int) (appear * (i % 3 == 0 ? 255 : 110)) << 24 | NEBULA[ring * 2]);
            }
        }

        int[][] parts = parts(slim);
        int index = 0;
        for (int p = 0; p < parts.length; p++) {
            int[] part = parts[p];
            for (int row = 0; row < part[3]; row++) {
                for (int col = 0; col < part[2]; col++, index++) {
                    int gx = part[0] + col, gy = part[1] + row;
                    float delay = (31 - gy) / 31f * 1.4f + rnd(index, 1) * 0.3f;
                    float k = Math.max(0f, Math.min(1f, (t - delay) / 1.1f));
                    if (k <= 0f && t < delay - 0.35f) continue;
                    float e = SelectMenu.ease(k);
                    double angle = rnd(index, 2) * Math.PI * 2 + (1f - e) * 5.0;
                    float radius = h * (0.35f + 0.5f * rnd(index, 3)) * (1f - e);
                    int x = Math.round(left + gx * px + (float) Math.cos(angle) * radius);
                    int y = Math.round(top + gy * px + (float) Math.sin(angle) * radius * 0.6f);
                    int size = px + Math.round((1f - e) * px * rnd(index, 4));
                    int tone = NEBULA[index % NEBULA.length];
                    if (k < 1f) {
                        g.fill(x + side, y - side, x + size + side, y, 0xFF000000 | tone);
                        g.fill(x + size, y - side, x + size + side, y + size - side, 0xFF2A1650);
                    }
                    g.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, part[4] + col, part[5] + row,
                            size, size, 1, 1, 64, 64);
                    g.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, OUTER[p][0] + col, OUTER[p][1] + row,
                            size, size, 1, 1, 64, 64);
                    float reveal = Math.max(0f, Math.min(1f, (t - delay - 1.1f) / 0.45f));
                    if (reveal < 1f) g.fill(x, y, x + size, y + size, (int) (225 * (1f - reveal)) << 24 | tone);
                }
            }
        }
        g.nextStratum();
        if (t > 2.4f) {
            int alpha = (int) (255 * Math.min(1f, (t - 2.4f) * 3f));
            g.drawCenteredString(mc.font, mc.player.getName().getString(), w / 2, top - 12, alpha << 24 | 0xFFFFFF);
        }
        float flash = Math.max(0f, (t - (Journey.ASSEMBLE_END - 0.45f)) / 0.45f);
        if (flash > 0f) g.fill(0, 0, w, h, (int) (55 * Math.min(1f, flash)) << 24 | 0xB78AFF);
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
