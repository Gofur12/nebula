package dev.nebula.client.mixin;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.theme.Theme;
import dev.nebula.client.theme.ThemeManager;
import dev.nebula.client.ui.render.Draw;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Adds Nebula's theme-aware glass treatment to the player inventory slots.
 * The vanilla render path is intentionally retained so the player preview,
 * crafting recipe area, item rendering, slot actions and tooltips keep working.
 */
@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin {
    @Shadow protected int leftPos;
    @Shadow protected int topPos;
    @Shadow protected int imageWidth;
    @Shadow protected int imageHeight;

    @Shadow @Final protected net.minecraft.world.inventory.InventoryMenu menu;

    @Inject(method = "renderBg", at = @At("TAIL"))
    private void nebula$inventoryGlass(GuiGraphics graphics, float partialTick,
                                       int mouseX, int mouseY, CallbackInfo ci) {
        NebulaConfig config = NebulaConfig.get();
        if (config == null || !config.menuSkin) return;

        Theme theme = ThemeManager.current();
        boolean light = ThemeManager.LIGHT_ID.equals(theme.id());
        Draw.quality = config.quality;
        Draw.alpha = 1.0f;

        int panelX = leftPos;
        int panelY = topPos;
        int panelW = imageWidth;
        int panelH = imageHeight;
        int radius = Math.max(3, Math.min(12, config.uiRoundness / 8));

        // A restrained rim frames the vanilla inventory surface without
        // covering the 3D player preview or the crafting/result artwork.
        int rim = Draw.argb(light ? theme.accent() : 0xFFFFFF, light ? 0.42f : 0.28f);
        Draw.outline(graphics, panelX, panelY, panelW, panelH, radius, rim);
        Draw.outline(graphics, panelX + 1, panelY + 1, panelW - 2, panelH - 2,
                Math.max(2, radius - 1), Draw.argb(theme.accent2(), 0.16f));

        // Re-skin slot wells after vanilla's background texture, before item
        // stacks are drawn. Slot coordinates remain owned by Minecraft.
        for (Slot slot : menu.slots) {
            int x = leftPos + slot.x - 1;
            int y = topPos + slot.y - 1;
            boolean hovered = mouseX >= x && mouseX < x + 18
                    && mouseY >= y && mouseY < y + 18;
            int top = Draw.argb(light ? 0xFFFFFF : theme.bgTop(),
                    hovered ? (light ? 0.82f : 0.58f) : (light ? 0.64f : 0.42f));
            int bottom = Draw.argb(light ? theme.bgBottom() : theme.bgBottom(),
                    hovered ? 0.66f : 0.48f);
            Draw.roundGradient(graphics, x, y, 18, 18, Math.max(2, radius - 2), top, bottom);
            Draw.outline(graphics, x, y, 18, 18, Math.max(2, radius - 2),
                    Draw.argb(hovered ? theme.accent() : (light ? theme.accent2() : 0xFFFFFF),
                            hovered ? 0.88f : 0.30f));
            if (hovered) {
                Draw.outline(graphics, x + 1, y + 1, 16, 16, Math.max(1, radius - 3),
                        Draw.argb(theme.accent(), 0.44f));
            }
        }
    }
}
