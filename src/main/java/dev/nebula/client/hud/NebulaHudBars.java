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
        if (!states.getOrDefault("nebula_status_bars", false)) return 0;
        return states.getOrDefault("hud_bars_aurora", false) ? 2 : 1;
    }

    public static void select(int style) {
        var states = NebulaConfig.get().moduleStates;
        states.put("nebula_status_bars", style != 0);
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

    // Compact pixel HUD. Positions follow the vanilla survival layout.
    // Hand-drawn 9x9 sprites: outline, highlight, body and shade.
    private static final String[][] SPRITES = {
        {".##..##..", "#hh##hh#.", "#hbbbb b#".replace(" ", ""), "#bbbbbbb#", "#bbbbbsb#", ".#bbbsb#.", "..#bbs#..", "...#bs...", "....#...."},
        {".....###.", "....#hhb#", "...#hbbb#", "..#hbbbs#", "..#bbbs#.", "...#bs#..", "..#ss#...", ".#ww#....", ".#w#....."},
        {".##...##.", "#hb#.#bh#", "#hbbbbb b#".replace(" ", ""), "##bbbbb##", ".#bbbbb#.", ".#bbhbb#.", ".#bbbbb#.", ".#sssss#.", "..#####.."}
    };
    private static final int[] BASE = {0xFFCE438F, 0xFFAD654D, 0xFF7989AA};
    private static final int[] SHADE = {0xFF81305F, 0xFF703D38, 0xFF485672};
    private static final int[] HI = {0xFFFF9CCB, 0xFFF0B184, 0xFFC6D8F3};
    private static int spriteColor(int type, char p, boolean filled) {
        if (!filled) return 0xFF392D40;
        return switch (p) {
            case '#' -> 0xFF292333;
            case 'h' -> HI[type];
            case 's' -> SHADE[type];
            case 'w' -> 0xFFE5D8C9;
            default -> BASE[type];
        };
    }

    private static void pixelIcon(GuiGraphics g, int x, int y, int type, float amount) {
        String[] sprite = SPRITES[type];
        // Batch adjacent same-colour pixels into one fill. Keep the original
        // silhouette and half-icon boundary without per-pixel draw calls.
        for (int row = 0; row < sprite.length; row++) {
            String pixels = sprite[row];
            int limit = Math.min(9, pixels.length());
            int col = 0;
            while (col < limit) {
                char p = pixels.charAt(col);
                if (p == '.') { col++; continue; }
                boolean filled = amount >= 1f || (amount > 0 && col < 4);
                int color = spriteColor(type, p, filled);
                int end = col + 1;
                while (end < limit && pixels.charAt(end) != '.') {
                    boolean nextFilled = amount >= 1f || (amount > 0 && end < 4);
                    if (spriteColor(type, pixels.charAt(end), nextFilled) != color) break;
                    end++;
                }
                g.fill(x + col, y + row, x + end, y + row + 1, color);
                col = end;
            }
        }
    }
    private static void pixelRow(GuiGraphics g, int x, int y, int type, float units, boolean reverse) {
        for (int i = 0; i < 10; i++) {
            int pos = reverse ? x - i * 8 : x + i * 8;
            pixelIcon(g, pos, y, type, Math.max(0f, Math.min(1f, units - i)));
        }
    }
    private static float previousHealth = -1f;
    private static Object previousPlayer;
    private static long flashUntil;
    public static boolean customActive() {
        Minecraft mc = Minecraft.getInstance();
        var p = mc.player;
        return style() != 0 && p != null && mc.gameMode != null && mc.gameMode.canHurtPlayer()
                && p.getMaxHealth() == 20f && p.getAbsorptionAmount() == 0f;
    }

    public static void render(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        var p = mc.player;
        if (p == null || mc.gameMode == null || !mc.gameMode.canHurtPlayer()) {
            previousPlayer = null; previousHealth = -1f; flashUntil = 0; return;
        }
        int cx = g.guiWidth() / 2, bottom = g.guiHeight();
        float health = p.getHealth();
        // Only replace the standard single-row survival layout; preserve vanilla
        // for extra hearts, absorption and other nonstandard layouts.
        if (customActive()) {
            pixelRow(g, cx - 91, bottom - 39, 0, health / 2f, false);
            pixelRow(g, cx + 82, bottom - 39, 1, p.getFoodData().getFoodLevel() / 2f, true);
            if (p.getArmorValue() > 0)
                pixelRow(g, cx - 91, bottom - 49, 2, p.getArmorValue() / 2f, false);
        }
        if (previousPlayer != p) { previousPlayer = p; previousHealth = health; flashUntil = 0; }
        boolean enabled = NebulaConfig.get().moduleStates.getOrDefault("hud_status_effect", false);
        long now = System.currentTimeMillis();
        if (enabled && health < previousHealth) flashUntil = now + 160;
        previousHealth = health;
        if (!enabled) { flashUntil = 0; return; }
        if (now < flashUntil) {
            int alpha = (int)(50 * (flashUntil - now) / 160);
            g.fill(cx - 91, bottom - 29, cx - 10, bottom - 28, (alpha << 24) | 0xC784FF);
        }
    }
}
