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

    // 9x9 pixel silhouettes. Empty and half icons use the same geometry.
    private static final int[][] ICONS = {
        {0x066,0x0FF,0x1FF,0x1FF,0x0FE,0x07C,0x038,0x010,0},
        {0x038,0x07C,0x0FE,0x1FF,0x1FF,0x1FF,0x0FE,0x0FE,0x06C},
        {0x01C,0x03E,0x07F,0x07F,0x03F,0x01E,0x00C,0x01C,0x018}
    };

    private static void statusIcon(GuiGraphics g, int x, int y, int type,
                                   float amount, int color, long now) {
        int[] mask = ICONS[type];
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                if ((mask[row] & (1 << (8 - col))) == 0) continue;
                boolean filled = amount >= 1f || (amount > 0f && col < 4);
                int c = filled ? color : 0xFF49394F;
                if (filled && row == 1 && col < 5) c = 0xFFFFE8F4;
                g.fill(x + col + 1, y + row + 1, x + col + 2, y + row + 2, 0x99000000);
                g.fill(x + col, y + row, x + col + 1, y + row + 1, c);
            }
        }
        if (amount >= 1f && NebulaConfig.get().animations
                && (now / 220 + x * 3L) % 13 == 0)
            sparkle(g, x + 6, y, 0xFFFFFF, now);
    }

    private static void icons(GuiGraphics g, int x, int y, int type,
                              float units, int color, long now) {
        for (int i = 0; i < 10; i++)
            statusIcon(g, x + i * 10, y, type,
                    Math.max(0f, Math.min(1f, units - i)), color, now);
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
            int style = style();
            // Both presets have complete icon rows; Crystal adds a progress strip.
            int y = bottom - (style == 1 ? 66 : 58);
            int panelY = y - 4;
            int panelH = style == 1 ? 33 : 23;
            glass(g, cx - 104, panelY, 208, panelH, style == 1 ? 10 : 6);
            Draw.outline(g, cx - 104, panelY, 208, panelH, style == 1 ? 10 : 6,
                    Draw.argb(accent, 0.8f));
            float healthUnits = hpNow * 10f;
            float foodUnits = foodNow * 10f;
            icons(g, cx - 100, y, 0, healthUnits,
                    hpNow < 0.3f ? 0xFFFF4D6D : 0xFFEF669D, now);
            icons(g, cx + 1, y, 2, foodUnits, 0xFFFFA83D, now);
            if (p.getArmorValue() > 0)
                icons(g, cx - 50, y - 12, 1,
                        Math.min(10f, p.getArmorValue() / 2f), 0xFFB4C9E7, now);
            if (style == 1) {
                bar(g, cx - 99, y + 13, 97, 4, hp, ghost, 0xFFEF669D, now);
                bar(g, cx + 2, y + 13, 97, 4, food, food, 0xFFFFA83D, now);
            } else {
                Draw.roundGradient(g, cx - 99, y + 13, 198, 2, 1,
                        Draw.argb(accent, 0.9f), Draw.argb(0xFF54D9FF, 0.8f));
            }
            if (anim) {
                sparkle(g, cx - 99, panelY, 0xFFFFFF, now);
                sparkle(g, cx + 98, panelY + panelH - 2, accent, now + 350);
            }
            if (p.getAirSupply() < p.getMaxAirSupply()) {
                float air = Math.max(0f, p.getAirSupply() / (float) p.getMaxAirSupply());
                bar(g, cx - 50, y - 17, 100, 4, air, air, 0xFF65CFFF, now);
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
