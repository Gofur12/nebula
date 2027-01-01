package dev.nebula.client.overlay;

import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.render.Draw;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** Layar penuh untuk menggeser dan mengubah ukuran overlay langsung. */
final class OverlayPlaceScreen extends Screen {
    private final Screen parent;
    private final Ui ui = new Ui();
    private final OverlayEditor editor = new OverlayEditor();
    private long lastNanos = System.nanoTime();

    OverlayPlaceScreen(Screen parent, String selected) {
        super(Component.literal("Atur Posisi Overlay"));
        this.parent = parent;
        editor.select(selected);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        long now = System.nanoTime();
        float dt = (now - lastNanos) / 1_000_000_000f;
        lastNanos = now;
        Draw.alpha = 1f;
        g.fill(0, 0, width, height, 0x40000000);
        editor.render(g, mouseX, mouseY, width, height);
        ui.begin(g, mouseX, mouseY, System.currentTimeMillis(), dt);
        ui.inputEnabled = true;
        g.drawCenteredString(font, "Geser gambar, tarik sudut untuk ubah ukuran", width / 2, height - 36, 0xFFFFFFFF);
        boolean done = ui.button("op-done", width / 2 - 40, height - 24, 80, 18, "Selesai", true);
        ui.end();
        if (done) onClose();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) return true;
        if (Math.abs(event.x() - width / 2.0) <= 40 && event.y() >= height - 24 && event.y() < height - 6) {
            ui.press(event.x(), event.y());
        } else {
            editor.press(event.x(), event.y(), width, height);
        }
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        editor.release();
        ui.release();
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        editor.drag(event.x(), event.y(), width, height);
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        editor.scroll(mouseX, mouseY, scrollY, width, height);
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_ESCAPE) onClose();
        return true;
    }

    @Override
    public void onClose() {
        editor.release();
        Minecraft.getInstance().setScreen(parent);
    }
}
