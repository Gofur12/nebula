package dev.nebula.client.hud;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.theme.ThemeManager;
import dev.nebula.client.ui.render.Draw;
import dev.nebula.client.ui.render.LiquidBackdrop;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.LivingEntity;

/** Centred status bars above the hotbar. Theme, light mode, transparency and animations follow the client. */
public final class NebulaHudBars {
    public static int style() {
        var states = NebulaConfig.get().moduleStates;
        return states.getOrDefault("hud_bars_crystal", false) ? 1
                : states.getOrDefault("hud_bars_aurora", false) ? 2 : 0;
    }

    public static void select(int style) {
        var states = NebulaConfig.get().moduleStates;
        states.put("hud_bars_crystal", style == 1);
        states.put("hud_bars_aurora", style == 2);
        NebulaConfig.save();
    }

    private static void sparkle(GuiGraphics g, int x, int y, int color, long now) {
        if (!NebulaConfig.get().animations) return;
        int a = 100 + (int)(100 * (0.5 + 0.5 * Math.sin(now / 180.0 + x)));
        int c = (a << 24) | (color & 0xFFFFFF);
        g.fill(x - 2, y, x + 3, y + 1, c);
        g.fill(x, y - 2, x + 1, y + 3, c);
    }

    private static float hp = 1f, ghost = 1f, food = 1f;
    private static long last;

    private NebulaHudBars() {}

    private static boolean light() {
        return ThemeManager.LIGHT_ID.equals(ThemeManager.current().id());
    }

    private static void glass(GuiGraphics g, int x, int y, int w, int h, int r) {
        NebulaConfig cfg = NebulaConfig.get();
        float back = 1f - cfg.transparency / 100f;
        boolean shader = LiquidBackdrop.draw(g, x, y, w, h, r);
        int base = light() ? 0xFFFFFF : ThemeManager.current().bgTop();
        float a = light() ? 0.40f + 0.30f * back : (shader ? 0.30f * back : 0.80f * back);
        Draw.round(g, x, y, w, h, r, Draw.argb(base, a));
    }

    /** Called (reflectively) by the custom hotbar so it uses the same glass as the menus. */
    public static void hotbar(GuiGraphics g, int x, int y, int w, int h) {
        glass(g, x, y, w, h, 8);
        int accent = ThemeManager.current().accent();
        Draw.roundGradient(g, x + 1, y + 1, w - 2, h - 2, 7, Draw.argb(0xFFFFFF, 0.14f), Draw.argb(accent, 0.22f));
        Draw.outline(g, x, y, w, h, 8, Draw.argb(accent, 0.75f));
    }

    private static void bar(GuiGraphics g, int x, int y, int w, int h, float fill, float trail, int color, long now) {
        Draw.round(g, x - 1, y - 1, w + 2, h + 2, (h + 2) / 2, Draw.argb(light() ? 0xFFFFFF : 0x000000, 0.65f));
        if (trail > fill) Draw.round(g, x, y, Math.round(w * trail), h, h / 2, 0xCCFFE3A3);
        int fw = Math.round(w * fill);
        if (fw <= 0) return;
        Draw.roundGradient(g, x, y, fw, h, h / 2,
                Draw.argb(ThemeManager.mixRgb(color, 0xFFFFFF, 0.45f), 1f),
                Draw.argb(ThemeManager.mixRgb(color, 0x000000, 0.15f), 1f));
        if (NebulaConfig.get().animations) {
            // light sweeping along the fill, plus two drifting stars
            int sx = x + (int) (now % 2400 / 2400f * (w + 20)) - 20;
            int from = Math.max(x + 2, sx), to = Math.min(x + fw - 2, sx + 14);
            if (to > from) g.fill(from, y + 1, to, y + h - 1, 0x55FFFFFF);
            for (int i = 0; i < 2; i++) {
                int px = x + (int) ((now / 30 + i * 67L) % Math.max(1, fw));
                g.fill(px, y + 1 + i, px + 1, y + 2 + i, 0xCCFFFFFF);
            }
        }
    }

    private static void heart(GuiGraphics g, int x, int y, int color) {
        // Pixel heart, with a small glint on the upper lobe.
        int[] rows = {0x66, 0xFF, 0xFF, 0x7E, 0x3C, 0x18};
        for (int row = 0; row < rows.length; row++) {
            for (int col = 0; col < 8; col++) {
                if ((rows[row] & (1 << (7 - col))) != 0)
                    g.fill(x + col, y + row, x + col + 1, y + row + 1, color);
            }
        }
        g.fill(x + 1, y + 1, x + 3, y + 2, 0xCCFFFFFF);
    }

    private static void centered(GuiGraphics g, String s, int cx, int y) {
        var font = Minecraft.getInstance().font;
        g.drawString(font, s, cx - font.width(s) / 2, y, 0xFFFFFFFF, true);
    }

    public static void render(GuiGraphics g) {
        if (style() == 0) return;
        Minecraft mc = Minecraft.getInstance();
        var p = mc.player;
        if (p == null || mc.gameMode == null) return;
        boolean survival = mc.gameMode.canHurtPlayer();
        LivingEntity mount = p.getVehicle() instanceof LivingEntity l ? l : null;
        if (!survival && mount == null) return;

        long now = System.currentTimeMillis();
        float dt = Math.min(0.1f, (now - last) / 1000f);
        last = now;
        boolean anim = NebulaConfig.get().animations;
        float hpNow = Math.min(1f, p.getHealth() / Math.max(1f, p.getMaxHealth()));
        float foodNow = p.getFoodData().getFoodLevel() / 20f;
        float k = anim ? Math.min(1f, dt * 10f) : 1f;
        hp += (hpNow - hp) * k;
        food += (foodNow - food) * k;
        ghost = anim && ghost > hp ? Math.max(hp, ghost - dt * 0.35f) : hp;

        int cx = g.guiWidth() / 2, bottom = g.guiHeight();
        int accent = ThemeManager.current().accent();

        if (survival) {
            if (style() == 1) {
                glass(g, cx - 108, bottom - 71, 216, 32, 12);
                Draw.outline(g, cx - 108, bottom - 71, 216, 32, 12, Draw.argb(accent, 0.65f));
            } else {
                glass(g, cx - 80, bottom - 64, 160, 17, 7);
                glass(g, cx - 59, bottom - 48, 118, 8, 4);
                Draw.outline(g, cx - 80, bottom - 64, 160, 17, 7, Draw.argb(accent, 0.75f));
            }
            if (anim) {
                sparkle(g, cx - 76, bottom - 66, 0xFFFFFF, now);
                sparkle(g, cx + 76, bottom - 66, accent, now + 350);
            }
            if (hpNow < 0.3f && anim) {
                float pulse = 0.25f + 0.25f * (float) Math.sin(now / 130.0);
                Draw.outline(g, cx - 108, bottom - 71, 216, 32, 12, Draw.argb(0xFF4D6D, pulse + 0.3f));
            }
            heart(g, cx - 87, bottom - 59, hpNow < 0.3f ? 0xFFFF4D6D : 0xFFEF669D);
            bar(g, cx - 75, bottom - 60, 150, 9, hp, ghost, hpNow < 0.3f ? 0xFF4D6D : accent, now);
            String text = (int) Math.ceil(p.getHealth()) + "/" + (int) p.getMaxHealth();
            if (p.getAbsorptionAmount() > 0) text += " +" + (int) Math.ceil(p.getAbsorptionAmount());
            centered(g, text, cx, bottom - 59);
            bar(g, cx - 55, bottom - 47, 110, 4, food, food, 0xFFC46B, now);

            if (p.getArmorValue() > 0) {
                Draw.round(g, cx - 101, bottom - 64, 18, 18, 9, Draw.argb(accent, 0.90f));
                Draw.round(g, cx - 99, bottom - 62, 14, 14, 7, 0xDD171033);
                centered(g, Integer.toString(p.getArmorValue()), cx - 92, bottom - 59);
            }
            if (p.getAirSupply() < p.getMaxAirSupply()) {
                float air = Math.max(0f, p.getAirSupply() / (float) p.getMaxAirSupply());
                Draw.round(g, cx + 84, bottom - 64, 18, 18, 9, 0xDD171033);
                centered(g, Integer.toString(Math.round(air * 10)), cx + 93, bottom - 59);
            }
        }
        if (survival && p.getAbsorptionAmount() > 0) {
            float amount = Math.min(1f, p.getAbsorptionAmount() / Math.max(1f, p.getMaxHealth()));
            bar(g, cx - 75, bottom - 74, 150, 4, amount, amount, 0xFFD45C, now);
        }
        if (mount != null) {
            float m = Math.min(1f, mount.getHealth() / Math.max(1f, mount.getMaxHealth()));
            bar(g, cx - 55, bottom - 81, 110, 6, m, m, 0x6EE7E0, now);
            centered(g, (int) Math.ceil(mount.getHealth()) + "/" + (int) mount.getMaxHealth(), cx, bottom - 92);
        }
    }
}
