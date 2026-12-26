package dev.nebula.client.ui.menu;

import dev.nebula.client.ui.render.Draw;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;

/** Percikan saat layar disentuh dan bintang jatuh di title screen. */
public final class TitleEffects {
    private record Burst(double x, double y, long at, int color) {}

    private final List<Burst> bursts = new ArrayList<>();

    public void add(double x, double y, int color) {
        if (bursts.size() > 12) bursts.remove(0);
        bursts.add(new Burst(x, y, System.currentTimeMillis(), color));
    }

    public void draw(GuiGraphics g, long now) {
        bursts.removeIf(b -> now - b.at() > 900);
        for (Burst b : bursts) {
            float t = (now - b.at()) / 900f;
            float fade = (1f - t) * (1f - t);
            int color = Draw.argb(b.color(), fade);
            float spread = 6f + 34f * (1f - fade);
            for (int i = 0; i < 10; i++) {
                double a = i * Math.PI / 5 + b.at() % 7;
                int x = (int) (b.x() + Math.cos(a) * spread);
                int y = (int) (b.y() + Math.sin(a) * spread + 14 * t * t);
                g.fill(x, y, x + 2, y + 2, color);
            }
            // bintang jatuh
            for (int i = 0; i < 14; i++) {
                int x = (int) (b.x() + t * 150 - i * 4);
                int y = (int) (b.y() - 30 + t * 70 - i * 2);
                g.fill(x, y, x + 2, y + 1, Draw.argb(0xFFFFFF, fade * (1f - i / 14f)));
            }
        }
    }
}
