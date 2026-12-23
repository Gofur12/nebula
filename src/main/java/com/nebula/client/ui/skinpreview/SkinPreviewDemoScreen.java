package com.nebula.client.ui.skinpreview; // TODO: sesuaikan dengan package client kamu

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/**
 * Contoh integrasi SkinPreviewWidget (MC 1.21.11, Yarn).
 *
 * Buka untuk testing, misalnya dari tombol / keybind:
 *     MinecraftClient.getInstance().setScreen(new SkinPreviewDemoScreen());
 *
 * Kalau UI Nebula punya sistem panel sendiri (Liquid Glass, portrait/landscape),
 * cukup salin 4 hal ini ke screen/panel kamu:
 *   1. buat widget      -> new SkinPreviewWidget(SkinPreviewWidget.localPlayerSkin())
 *   2. di init()/resize -> preview.placeOnLeft(width, height)
 *   3. di render()      -> preview.render(ctx, mouseX, mouseY)
 *   4. teruskan mouseClicked / mouseDragged / mouseReleased
 */
public class SkinPreviewDemoScreen extends Screen {

    private final SkinPreviewWidget preview =
            new SkinPreviewWidget(SkinPreviewWidget.localPlayerSkin());

    public SkinPreviewDemoScreen() {
        super(Text.literal("Skin Preview"));
    }

    @Override
    protected void init() {
        // dipanggil lagi otomatis saat ukuran layar / GUI scale / orientasi berubah
        preview.placeOnLeft(this.width, this.height);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta); // background + widget bawaan
        preview.render(context, mouseX, mouseY);
    }

    // --- Input: di 1.21.9+ event mouse dibungkus Click ---

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (preview.mouseClicked(click.x(), click.y(), click.button())) return true;
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (preview.mouseDragged(click.x(), click.y(), click.button(), offsetX, offsetY)) return true;
        return super.mouseDragged(click, offsetX, offsetY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (preview.mouseReleased(click.x(), click.y(), click.button())) return true;
        return super.mouseReleased(click);
    }
}
