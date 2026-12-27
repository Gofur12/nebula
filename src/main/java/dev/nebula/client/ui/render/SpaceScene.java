package dev.nebula.client.ui.render;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Adegan menu utama: dek observatorium melayang di luar angkasa.
 * Semuanya digambar dari bentuk sederhana supaya ringan di HP.
 */
public final class SpaceScene {
    private SpaceScene() {}

    /** 0..2 adegan luar angkasa, 3 latar polos untuk HP lemah. */
    public static final String[] NAMES = { "Observatorium", "Aurora", "Sabuk Asteroid", "Polos" };
    private static int scene = -1;
    private static int droneX, droneY, droneR;
    private static long petAt;

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("nebula-scene.txt");
    }

    public static int scene() {
        if (scene < 0) {
            scene = 0;
            try {
                scene = Math.floorMod(Integer.parseInt(Files.readString(file()).trim()), NAMES.length);
            } catch (IOException | NumberFormatException ignored) {
                // belum pernah dipilih
            }
        }
        return scene;
    }

    public static void nextScene() {
        scene = (scene() + 1) % NAMES.length;
        try {
            Files.writeString(file(), Integer.toString(scene));
        } catch (IOException ignored) {
            // pilihan tetap berlaku sampai game ditutup
        }
    }

    static void placeDrone(float x, float y, float radius) {
        droneX = Math.round(x);
        droneY = Math.round(y);
        droneR = Math.max(6, Math.round(radius));
    }

    public static long sincePet() {
        return System.currentTimeMillis() - petAt;
    }

    /** Sentuh drone untuk mengajaknya bermain. */
    public static boolean nearPet(double x, double y) {
        return scene() != 3 && Math.hypot(x - droneX, y - droneY) <= droneR * 2.2;
    }

    public static boolean tapPet(double x, double y) {
        if (scene() == 3 || Math.hypot(x - droneX, y - droneY) > droneR * 2.2) return false;
        petAt = System.currentTimeMillis();
        return true;
    }

    /** feetX/feetY: posisi kaki pemain di layar. mx/my: posisi kursor -0.5..0.5 untuk parallax. */
    public static void draw(GuiGraphics g, int w, int h, int feetX, int feetY, float scale,
                            float mx, float my, long now, boolean animate) {
        float t = animate ? (now % 3_600_000L) / 1000f : 0f;
        int look = scene();
        g.fillGradient(0, 0, w, h, 0xFF04020E, look == 1 ? 0xFF062436 : look == 2 ? 0xFF241024 : 0xFF170A34);

        // Lapisan jauh: kabut nebula, bintang, dan planet bercincin.
        int fx = Math.round(-mx * 6), fy = Math.round(-my * 4);
        Draw.radial(g, w / 4 + fx, h / 3 + fy, h * 2 / 3, 0x7A2BD6, 0.22f);
        Draw.radial(g, w * 3 / 4 + fx, h * 2 / 3 + fy, h / 2, 0xD6409F, 0.14f);
        int stars = Draw.quality == 0 ? 16 : Draw.quality == 1 ? 40 : 70;
        for (int i = 0; i < stars; i++) {
            int sx = Math.floorMod(i * 7919 + 131, w + 1) + fx;
            int sy = Math.floorMod(i * 3571 + 57, h + 1) + fy;
            int alpha = 70 + (int) (90 * (0.5 + 0.5 * Math.sin(t * 1.6 + i)));
            int size = i % 11 == 0 ? 2 : 1;
            g.fill(sx, sy, sx + size, sy + size, Draw.col((alpha << 24) | 0xE8DCFF));
        }
        int px = w * 2 / 3 + fx * 2, py = h / 5 + fy * 2, pr = Math.max(10, Math.min(40, h / 9));
        Draw.radial(g, px, py, pr * 2, 0x9A6BFF, 0.25f);
        Draw.circle(g, px, py, pr, 0xFF4A2C8F);
        Draw.circle(g, px - pr / 4, py - pr / 4, pr * 2 / 3, 0x709A74E8);
        g.fill(px - pr * 8 / 5, py + 1, px + pr * 8 / 5, py + 3, Draw.col(0x88C9A8FF));

        if (look == 1 && Draw.quality > 0) {
            // Pita aurora bergelombang.
            for (int band = 0; band < 3; band++) {
                for (int x = 0; x < w; x += 6) {
                    int top = (int) (h * (0.10f + band * 0.09f) + Math.sin(x * 0.018 + t * 0.7 + band * 2) * h * 0.05);
                    int tone = band == 0 ? 0x4DFFC3 : band == 1 ? 0x6BB8FF : 0xC07BFF;
                    g.fillGradient(x, top, x + 6, top + h / 7, Draw.col(0x3A000000 | tone), tone);
                }
            }
        } else if (look == 2 && Draw.quality > 0) {
            // Batu asteroid melayang pelan.
            for (int i = 0; i < 14; i++) {
                int size = 3 + i % 5 * 2;
                int x = Math.floorMod((int) (i * 197 + t * (3 + i % 4)), w + 40) - 20;
                int y = Math.floorMod(i * 89, Math.max(1, h * 2 / 3)) + (int) (Math.sin(t * 0.6 + i) * 4);
                Draw.round(g, x, y, size * 2, size * 3 / 2, size / 2, 0xFF3D2F4A);
                g.fill(x + 2, y + 2, x + size, y + 4, Draw.col(0x60C9A8FF));
            }
        }

        // Meteor yang lewat sesekali.
        float meteor = (t % 7f) / 0.9f;
        if (Draw.quality > 0 && animate && meteor < 1f) {
            int hx = (int) (w * (0.15f + 0.45f * meteor)), hy = (int) (h * (0.05f + 0.25f * meteor));
            for (int i = 0; i < 10; i++) {
                g.fill(hx - i * 5, hy - i * 2, hx - i * 5 + 5, hy - i * 2 + 1,
                        Draw.col(((200 - i * 19) << 24) | 0xFFFFFF));
            }
        }

        // Dek observatorium: lantai belah ketupat dengan sisi tebal dan lampu tepi.
        int bob = (int) Math.round(Math.sin(t * 0.8) * 1.5 * scale);
        int cx = feetX + Math.round(36 * scale) + Math.round(mx * 4);
        int cy = feetY + bob;
        int half = Math.round(118 * scale), depth = Math.max(6, Math.round(34 * scale));
        int thick = Math.max(3, Math.round(14 * scale));
        Draw.radial(g, cx, cy + depth + thick, half, 0x8B4DFF, 0.30f);
        for (int row = -depth; row <= depth; row += 2) {
            int wide = Math.round(half * (1f - Math.abs(row) / (float) (depth + 1)));
            if (row >= 0) g.fill(cx - wide, cy + row, cx + wide, cy + row + thick, Draw.col(0xFF1C1238));
        }
        for (int row = -depth; row <= depth; row += 2) {
            int wide = Math.round(half * (1f - Math.abs(row) / (float) (depth + 1)));
            g.fill(cx - wide, cy + row, cx + wide, cy + row + 2, Draw.col(0xFF3A2866));
            g.fill(cx - wide, cy + row, cx - wide + 2, cy + row + 2, Draw.col(0xFFB98CFF));
            g.fill(cx + wide - 2, cy + row, cx + wide, cy + row + 2, Draw.col(0xFFE46BD0));
        }

        // Kristal energi pengganti api unggun.
        int kx = cx + Math.round(62 * scale), ky = cy + Math.round(2 * scale);
        float flicker = 0.85f + 0.15f * (float) Math.sin(t * 7.3) * (float) Math.sin(t * 3.1);
        Draw.radial(g, kx, ky - Math.round(18 * scale), Math.round(58 * scale), 0xC45BFF, 0.34f * flicker);
        crystal(g, kx, ky, Math.round(11 * scale), Math.round(38 * scale), 0xFFD59BFF);
        crystal(g, kx - Math.round(12 * scale), ky + 2, Math.round(7 * scale), Math.round(22 * scale), 0xFF9C6BFF);
        crystal(g, kx + Math.round(11 * scale), ky + 3, Math.round(7 * scale), Math.round(17 * scale), 0xFFF07AD8);
        for (int i = 0; i < (Draw.quality == 0 ? 2 : 8); i++) {
            float life = (t * 0.45f + i * 0.125f) % 1f;
            int ex = kx + (int) (Math.sin(i * 2.4 + t) * 14 * scale);
            int ey = ky - (int) ((10 + life * 62) * scale);
            g.fill(ex, ey, ex + 2, ey + 2, Draw.col(((int) (220 * (1 - life)) << 24) | 0xF0C8FF));
        }

        // Drone teman yang melayang di samping pemain.
        long since = System.currentTimeMillis() - petAt;
        boolean happy = since < 1400;
        float spin = happy ? since / 1400f : 0f;
        int dx = feetX - Math.round(52 * scale) + (int) (Math.sin(t * 0.9) * 5 * scale)
                + Math.round(mx * 14 * scale) + (int) (Math.sin(spin * Math.PI * 4) * 16 * scale);
        int dy = feetY - Math.round(150 * scale) + (int) (Math.sin(t * 1.7) * 6 * scale)
                - (int) (Math.sin(spin * Math.PI) * 22 * scale);
        int dr = Math.max(4, Math.round(11 * scale));
        droneX = dx;
        droneY = dy;
        droneR = dr;
        Draw.radial(g, dx, dy, dr * 3, happy ? 0xFF7AD8 : 0x69DFFF, happy ? 0.40f : 0.22f);
        Draw.circle(g, dx, dy, dr, 0xFFE9E4F7);
        Draw.round(g, dx - dr * 2 / 3, dy - dr / 3, dr * 4 / 3, Math.max(2, dr * 2 / 3), 2, 0xFF1B1033);
        int eye = happy ? 0xFFFF7AD8 : 0xFF69DFFF;
        g.fill(dx - dr / 3, dy - 1, dx - dr / 3 + 2, dy + 1, Draw.col(eye));
        g.fill(dx + dr / 4, dy - 1, dx + dr / 4 + 2, dy + 1, Draw.col(eye));
        if (happy) {
            // Hati kecil naik dari drone.
            for (int i = 0; i < 3; i++) {
                int hx = dx + (i - 1) * dr * 2, hy = dy - dr - (int) (spin * (18 + i * 8) * scale);
                int color = Draw.col(((int) (255 * (1 - spin)) << 24) | 0xFF7AD8);
                g.fill(hx - 3, hy, hx - 1, hy + 2, color);
                g.fill(hx + 1, hy, hx + 3, hy + 2, color);
                g.fill(hx - 3, hy + 2, hx + 3, hy + 3, color);
                g.fill(hx - 2, hy + 3, hx + 2, hy + 4, color);
                g.fill(hx - 1, hy + 4, hx + 1, hy + 5, color);
            }
        }
    }

    private static void crystal(GuiGraphics g, int x, int base, int width, int height, int color) {
        int half = Math.max(2, width / 2), tip = Math.max(3, height / 4);
        for (int i = 0; i < tip; i += 2) {
            int wide = Math.max(1, half * (i + 2) / tip);
            g.fill(x - wide, base - height + i, x + wide, base - height + i + 2, Draw.col(color));
        }
        g.fill(x - half, base - height + tip, x + half, base, Draw.col(color));
        g.fill(x - half, base - height + tip, x - half / 3, base, Draw.col(0x50FFFFFF));
    }

    /** Transisi meluncur ke luar angkasa. progress 0..1. */
    public static void warp(GuiGraphics g, int w, int h, float progress) {
        int cx = w / 2, cy = h / 2;
        g.fill(0, 0, w, h, Draw.col((int) (235 * progress) << 24 | 0x0A0420));
        for (int i = 0; i < (Draw.quality == 0 ? 16 : 60); i++) {
            double angle = i * 2.39996;
            float reach = (progress * 1.6f + (i % 7) / 7f * 0.35f) * Math.max(w, h) * 0.55f;
            for (int k = 0; k < (Draw.quality == 0 ? 1 : 4); k++) {
                float at = reach - k * progress * 9f;
                if (at < 8) continue;
                int x = cx + (int) (Math.cos(angle) * at), y = cy + (int) (Math.sin(angle) * at);
                g.fill(x, y, x + 2, y + 2, Draw.col(((220 - k * 50) << 24) | 0xD9C2FF));
            }
        }
        Draw.radial(g, cx, cy, (int) (h * progress), 0xB06BFF, 0.35f * progress);
    }
}
