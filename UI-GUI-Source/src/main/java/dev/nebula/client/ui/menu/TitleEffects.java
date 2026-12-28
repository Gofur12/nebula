package dev.nebula.client.ui.menu;

import dev.nebula.client.ui.render.Draw;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;

/** Efek sentuhan title screen; bentuknya mengikuti latar yang sedang dipakai. */
public final class TitleEffects {
    private record Burst(double x, double y, long at, int color, int style) {}

    private final List<Burst> bursts = new ArrayList<>();

    public void add(double x, double y, int color) {
        add(x, y, color, 0);
    }

    /** style: 0 observatorium, 1 aurora, 2 asteroid, 3 polos, 4 badai, 5 cyber, 6 galaksi. */
    public void add(double x, double y, int color, int style) {
        if (bursts.size() > 12) bursts.remove(0);
        bursts.add(new Burst(x, y, System.currentTimeMillis(), color, style));
    }

    public void draw(GuiGraphics g, long now) {
        bursts.removeIf(b -> now - b.at() > 900);
        for (Burst b : bursts) {
            float t = (now - b.at()) / 900f;
            float fade = (1f - t) * (1f - t);
            switch (b.style()) {
                case 1, 3 -> ripple(g, b, t, fade);
                case 2 -> debris(g, b, t, fade);
                case 4 -> lightning(g, b, t, fade);
                case 5 -> data(g, b, t, fade);
                case 6 -> spiral(g, b, t, fade);
                default -> sparks(g, b, t, fade);
            }
        }
    }

    private static void dot(GuiGraphics g, double x, double y, int w, int h, int color) {
        g.fill((int) x, (int) y, (int) x + w, (int) y + h, color);
    }

    private static void sparks(GuiGraphics g, Burst b, float t, float fade) {
        float spread = 6f + 34f * (1f - fade);
        for (int i = 0; i < 10; i++) {
            double a = i * Math.PI / 5 + b.at() % 7;
            dot(g, b.x() + Math.cos(a) * spread, b.y() + Math.sin(a) * spread + 14 * t * t, 2, 2,
                    Draw.argb(b.color(), fade));
        }
        for (int i = 0; i < 14; i++) { // bintang jatuh
            dot(g, b.x() + t * 150 - i * 4, b.y() - 30 + t * 70 - i * 2, 2, 1,
                    Draw.argb(0xFFFFFF, fade * (1f - i / 14f)));
        }
    }

    private static void ripple(GuiGraphics g, Burst b, float t, float fade) {
        for (int ring = 0; ring < 3; ring++) {
            float r = Math.max(0f, t - ring * 0.12f) * 70f;
            int color = Draw.argb(ring == 1 ? 0x7CFFB8 : 0x8FE4FF, fade * (1f - ring * 0.25f));
            for (int i = 0; i < 48; i++) {
                double a = i * Math.PI / 24;
                double wave = b.style() == 1 ? Math.sin(a * 5 + t * 14) * 3 : 0;
                dot(g, b.x() + Math.cos(a) * (r + wave), b.y() + Math.sin(a) * (r + wave) * 0.55, 2, 1, color);
            }
        }
    }

    private static void debris(GuiGraphics g, Burst b, float t, float fade) {
        for (int i = 0; i < 14; i++) {
            double a = i * 2.39996 + b.at() % 5;
            double r = t * (25 + (i * 13) % 40);
            int size = 2 + i % 3;
            dot(g, b.x() + Math.cos(a) * r, b.y() + Math.sin(a) * r + 40 * t * t, size, size,
                    Draw.argb(i % 3 == 0 ? 0xD99A6C : 0x8E7C8F, Math.min(1f, fade * 1.6f)));
        }
    }

    private static void lightning(GuiGraphics g, Burst b, float t, float fade) {
        if (t < 0.12f) g.fill(0, 0, g.guiWidth(), g.guiHeight(), Draw.argb(0xC9B8FF, 0.22f * (1f - t / 0.12f)));
        float life = Math.max(0f, 1f - t / 0.5f);
        if (life <= 0f) return;
        long seed = b.at() / 7 + (long) (t * 14);
        double x = b.x();
        for (int y = 0; y < b.y(); y += 5) {
            double next = b.x() + Math.sin((y + seed) * 12.9898) * 9 * Math.min(1.0, (b.y() - y) / 30.0);
            g.fill((int) Math.min(x, next), y, (int) Math.max(x, next) + 2, y + 2, Draw.argb(0xB48CFF, life * 0.8f));
            g.fill((int) next, y, (int) next + 1, y + 6, Draw.argb(0xFFFFFF, life));
            x = next;
        }
        sparks(g, b, t, fade);
    }

    private static void data(GuiGraphics g, Burst b, float t, float fade) {
        for (int i = 0; i < 18; i++) {
            int gx = (i % 6 - 3) * 8 + ((i * 7) % 5);
            double rise = t * (20 + (i * 17) % 45);
            if ((i + (int) (t * 20)) % 4 == 0) continue;
            dot(g, b.x() + gx, b.y() + (i / 6 - 1) * 8 - rise, 4, 4,
                    Draw.argb(i % 2 == 0 ? 0x35F5FF : 0xFF4FD8, fade));
        }
        int r = 4 + (int) (t * 40);
        int c = Draw.argb(0x35F5FF, fade);
        int x = (int) b.x(), y = (int) b.y();
        g.fill(x - r, y - r, x + r, y - r + 1, c);
        g.fill(x - r, y + r, x + r, y + r + 1, c);
        g.fill(x - r, y - r, x - r + 1, y + r, c);
        g.fill(x + r, y - r, x + r + 1, y + r, c);
    }

    private static void spiral(GuiGraphics g, Burst b, float t, float fade) {
        for (int arm = 0; arm < 3; arm++) {
            for (int i = 0; i < 16; i++) {
                double a = arm * Math.PI * 2 / 3 + i * 0.28 + t * 5;
                double r = i * 3.0 * (0.3 + t);
                dot(g, b.x() + Math.cos(a) * r, b.y() + Math.sin(a) * r * 0.6, 2, 2,
                        Draw.argb(arm == 0 ? 0x8FB8FF : arm == 1 ? 0xFF8AD6 : 0xFFE7B0, fade * (1f - i / 18f)));
            }
        }
    }
}
