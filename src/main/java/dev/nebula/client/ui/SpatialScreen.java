package dev.nebula.client.ui;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.input.NebulaKeybinds;
import dev.nebula.client.ui.render.Draw;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.function.BiConsumer;
import java.util.function.Predicate;

/** Spatial GUI: panel kaca melayang + parallax; toggle langsung membaca/menulis NebulaConfig. */
public final class SpatialScreen extends Screen {

    private static final class Toggle {
        final String name;
        final Predicate<NebulaConfig> get;
        final BiConsumer<NebulaConfig, Boolean> set;
        float anim;
        Toggle(String name, Predicate<NebulaConfig> get, BiConsumer<NebulaConfig, Boolean> set) {
            this.name = name;
            this.get = get;
            this.set = set;
        }
    }

    private static final String[] TITLES = {"Visual", "Interface", "HUD & Menu"};

    private final Toggle[][] panels = {
        {
            new Toggle("Cosmetics", c -> c.cosmeticsEnabled, (c, v) -> c.cosmeticsEnabled = v),
            new Toggle("Custom Sky", c -> c.customSkyEnabled, (c, v) -> c.customSkyEnabled = v),
            new Toggle("Cyberspace", c -> c.cyberspaceEnabled, (c, v) -> c.cyberspaceEnabled = v),
            new Toggle("Cyber Sky", c -> c.cyberspaceSkyEnabled, (c, v) -> c.cyberspaceSkyEnabled = v)
        }, {
            new Toggle("Liquid Glass", c -> c.liquidGlass, (c, v) -> c.liquidGlass = v),
            new Toggle("Glass Backdrop", c -> c.liquidBackdrop, (c, v) -> c.liquidBackdrop = v),
            new Toggle("Glow", c -> c.glowEnabled, (c, v) -> c.glowEnabled = v),
            new Toggle("Animations", c -> c.animations, (c, v) -> c.animations = v),
            new Toggle("Spatial GUI", c -> c.spatialGui, (c, v) -> c.spatialGui = v)
        }, {
            new Toggle("HUD", c -> c.hudEnabled, (c, v) -> c.hudEnabled = v),
            new Toggle("HUD Backdrop", c -> c.hudBackground, (c, v) -> c.hudBackground = v),
            new Toggle("Menu Skin", c -> c.menuSkin, (c, v) -> c.menuSkin = v),
            new Toggle("Inventory", c -> c.inventorySkinEnabled, (c, v) -> c.inventorySkinEnabled = v)
        }
    };

    private static final int W = 110, H = 138, GAP = 10, ROW = 22;
    private static final int ACCENT = 0x8B5CF6;

    private float scale = 1, open, px, py;
    private long last;

    private final Screen parent;

    public SpatialScreen(Screen parent) {
        super(Component.literal("Nebula Spatial"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        scale = Math.min(1f, Math.min(width / 380f, height / 150f));
        last = System.nanoTime();
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void onClose() { minecraft.setScreen(parent); }

    @Override
    public void removed() {
        while (NebulaKeybinds.open().consumeClick()) {
            // buang penekanan selama layar terbuka
        }
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (NebulaKeybinds.matches(event.key())) {
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void renderBackground(GuiGraphics c, int mx, int my, float delta) {
        c.fill(0, 0, width, height, 0x66050510);
    }

    private float panelX(int i) {
        return -(3 * W + 2 * GAP) / 2f + i * (W + GAP) + px * (i == 1 ? 7 : 3);
    }

    private float panelY(int i) {
        float bob = (float) Math.sin(System.currentTimeMillis() / 900.0 + i * 1.7) * 2f;
        float curve = i == 1 ? -4 : 4;
        return -H / 2f + curve + bob + py * (i == 1 ? 5 : 2) + (1 - open) * 30;
    }

    @Override
    public void render(GuiGraphics c, int mx, int my, float delta) {
        long now = System.nanoTime();
        float dt = Math.min((now - last) / 1e9f, 0.1f);
        last = now;

        NebulaConfig cfg = NebulaConfig.get();
        float ease = 1 - (float) Math.exp(-12 * dt);
        open += (1 - open) * ease;
        px += ((mx / (float) width - 0.5f) * 2 - px) * ease * 0.5f;
        py += ((my / (float) height - 0.5f) * 2 - py) * ease * 0.5f;

        var m = c.pose();
        m.pushMatrix();
        m.translate(width / 2f, height / 2f);
        m.scale(scale, scale);

        for (int i = 0; i < panels.length; i++) {
            m.pushMatrix();
            m.translate(panelX(i), panelY(i));

            Draw.round(c, 4, 7, W, H, 8, 0x55000000);              // bayangan
            Draw.round(c, -1, -1, W + 2, H + 2, 9, 0x55FFFFFF);    // tepi kaca
            Draw.round(c, 0, 0, W, H, 8, 0xD0141226);              // isi
            c.drawString(font, TITLES[i], 9, 8, 0xFFFFFFFF, false);
            c.fill(9, 19, 27, 20, 0xFF000000 | ACCENT);

            for (int j = 0; j < panels[i].length; j++) {
                Toggle tg = panels[i][j];
                boolean on = tg.get.test(cfg);
                tg.anim += ((on ? 1 : 0) - tg.anim) * ease;
                int y = 22 + j * ROW;

                c.drawString(font, tg.name, 9, y + 7, on ? 0xFFFFFFFF : 0xFFAAA8C0, false);
                int sx = W - 31;
                if (on) Draw.round(c, sx - 1, y + 4, 24, 14, 7, 0x44000000 | ACCENT); // glow
                Draw.round(c, sx, y + 5, 22, 12, 6, mix(0xFF3A3852, 0xFF000000 | ACCENT, tg.anim));
                Draw.round(c, sx + 1 + Math.round(10 * tg.anim), y + 6, 10, 10, 5, 0xFFFFFFFF);
            }
            m.popMatrix();
        }
        m.popMatrix();
        super.render(c, mx, my, delta);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
        if (click.button() == 0) {
            double x = (click.x() - width / 2.0) / scale;
            double y = (click.y() - height / 2.0) / scale;
            for (int i = 0; i < panels.length; i++) {
                double lx = x - panelX(i), ly = y - panelY(i) - 22;
                if (lx < 0 || lx >= W || ly < 0) continue;
                int j = (int) (ly / ROW);
                if (j < panels[i].length) {
                    NebulaConfig cfg = NebulaConfig.get();
                    Toggle tg = panels[i][j];
                    tg.set.accept(cfg, !tg.get.test(cfg));
                    if (cfg.autoSave) NebulaConfig.save();
                    if (!cfg.spatialGui) {
                        NebulaConfig.save();
                        onClose();
                    }
                    return true;
                }
            }
        }
        return super.mouseClicked(click, doubled);
    }

    private static int mix(int a, int b, float t) {
        int out = 0;
        for (int s = 0; s < 32; s += 8) {
            int ca = (a >>> s) & 255, cb = (b >>> s) & 255;
            out |= Math.round(ca + (cb - ca) * t) << s;
        }
        return out;
    }
}
