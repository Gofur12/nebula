package dev.nebula.client.ui.menu;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.ui.NebulaScreen;
import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiMode;
import dev.nebula.client.ui.render.Draw;
import dev.nebula.client.ui.render.SpaceScene;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;

/** Kartu pilihan background, dengan liquid glass yang sama seperti UI client. */
public final class BackgroundPickerScreen extends Screen {
    private final Screen parent;
    private final Ui ui = new Ui();
    private long lastNanos = System.nanoTime();

    public BackgroundPickerScreen(Screen parent) {
        super(Component.literal("Background"));
        this.parent = parent;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        MenuBackgrounds.draw(g, width, height, System.currentTimeMillis());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        long nano = System.nanoTime();
        float dt = (nano - lastNanos) / 1_000_000_000f;
        lastNanos = nano;
        Draw.alpha = 1f;
        Draw.quality = NebulaConfig.get().quality;

        int pw = Math.min(width - 8, 360), ph = Math.min(height - 8, 210);
        int px = (width - pw) / 2, py = (height - ph) / 2;
        int cw = (pw - 24) / 2, ch = (ph - 70) / 2;

        ui.begin(g, mouseX, mouseY, System.currentTimeMillis(), dt);
        ui.panel(px, py, pw, ph, 14);
        ui.textCentered("Pengaturan Title Screen", width / 2, py + 10, Ui.TEXT);

        MenuBackgrounds.Choice[] choices = MenuBackgrounds.Choice.values();
        for (int i = 0; i < choices.length; i++) {
            int x = px + 8 + (i % 2) * (cw + 8);
            int y = py + 28 + (i / 2) * (ch + 6);
            boolean selected = choices[i] == MenuBackgrounds.current();
            g.blit(RenderPipelines.GUI_TEXTURED, choices[i].thumbnail(), x, y, 0f, 0f,
                    cw, ch - 12, 640, 288, 640, 288);
            if (selected) Draw.outline(g, x - 2, y - 2, cw + 4, ch - 8, 3, 0xFF7CE0FF);
            ui.textCentered(choices[i].label, x + cw / 2, y + ch - 9, selected ? 0xFF7CE0FF : Ui.TEXT);
            if (ui.tap("bg:" + i, x, y, cw, ch)) MenuBackgrounds.select(choices[i]);
        }
        int by = py + ph - 26, bw = (pw - 32) / 3;
        if (MenuBackgrounds.current() == MenuBackgrounds.Choice.SCENE
                && ui.button("bg:scene", px + 8, by, bw, 20, SpaceScene.NAMES[SpaceScene.scene()], false))
            SpaceScene.nextScene();
        if (ui.button("bg:client", px + 16 + bw, by, bw, 20, "Nebula Settings", false)) {
            ui.end();
            NebulaConfig.get().lastPage = "SETTINGS";
            Minecraft.getInstance().setScreen(new NebulaScreen(UiMode.MOD_MENU, parent));
            return;
        }
        if (ui.button("bg:done", px + 24 + bw * 2, by, bw, 20, "Selesai", false)) {
            ui.end();
            onClose();
            return;
        }
        ui.end();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            NebulaBackdropRenderer.tap(event.x(), event.y());
            ui.press(event.x(), event.y());
        }
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        ui.release();
        return true;
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(parent);
    }
}
