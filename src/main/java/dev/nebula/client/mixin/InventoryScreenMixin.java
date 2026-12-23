package dev.nebula.client.mixin;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.theme.Theme;
import dev.nebula.client.theme.ThemeManager;
import dev.nebula.client.ui.render.Draw;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Two theme-aware inventory skins. Vanilla still owns the player preview,
 * crafting, stack rendering, slot hit testing, item movement and tooltips.
 */
@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin {
    @Shadow protected int leftPos;
    @Shadow protected int topPos;
    @Shadow protected int imageWidth;
    @Shadow protected int imageHeight;
    @Shadow @Final protected AbstractContainerMenu menu;

    @Inject(method = "renderBg", at = @At("TAIL"))
    private void nebula$inventoryGlass(GuiGraphics graphics, float partialTick,
                                       int mouseX, int mouseY, CallbackInfo ci) {
        NebulaConfig config = NebulaConfig.get();
        if (config == null || !config.menuSkin || !config.inventorySkinEnabled) return;

        Theme theme = ThemeManager.current();
        boolean light = ThemeManager.LIGHT_ID.equals(theme.id());
        boolean crystal = config.inventorySkinStyle == 1;
        Draw.quality = config.quality;
        Draw.alpha = 1.0f;

        int radius = Math.max(3, Math.min(12, config.uiRoundness / 8));
        int panelRim = Draw.argb(light ? theme.accent() : 0xFFFFFF, light ? 0.48f : 0.30f);
        Draw.outline(graphics, leftPos, topPos, imageWidth, imageHeight, radius, panelRim);
        Draw.outline(graphics, leftPos + 1, topPos + 1, imageWidth - 2, imageHeight - 2,
                Math.max(2, radius - 1), Draw.argb(theme.accent2(), 0.18f));

        // Aurora Bar: each inventory row sits in a continuous floating glass rail.
        // Crystal Wave intentionally leaves every slot independent.
        if (!crystal) {
            for (int i = 0; i < menu.slots.size(); i++) {
                Slot slot = menu.slots.get(i);
                boolean firstInRow = true;
                for (int j = 0; j < i; j++) {
                    if (menu.slots.get(j).y == slot.y) {
                        firstInRow = false;
                        break;
                    }
                }
                if (!firstInRow) continue;

                int minX = slot.x;
                int maxX = slot.x;
                for (int j = i + 1; j < menu.slots.size(); j++) {
                    Slot other = menu.slots.get(j);
                    if (other.y == slot.y) {
                        minX = Math.min(minX, other.x);
                        maxX = Math.max(maxX, other.x);
                    }
                }
                int x = leftPos + minX - 4;
                int y = topPos + slot.y - 3;
                int w = maxX - minX + 26;
                int railTop = Draw.argb(light ? 0xFFFFFF : theme.bgTop(), light ? 0.76f : 0.48f);
                int railBottom = Draw.argb(theme.bgBottom(), light ? 0.66f : 0.40f);
                Draw.roundGradient(graphics, x, y, w, 24, Math.min(11, radius + 2), railTop, railBottom);
                Draw.outline(graphics, x, y, w, 24, Math.min(11, radius + 2),
                        Draw.argb(theme.accent2(), 0.34f));
                Draw.line(graphics, x + 9, y + 1, x + w - 9, y + 1,
                        Draw.argb(0xFFFFFF, light ? 0.50f : 0.22f));
            }
        } else {
            // Crystal Wave's subtle wave rail is placed behind the floating tiles.
            for (int i = 0; i < menu.slots.size(); i++) {
                Slot slot = menu.slots.get(i);
                boolean firstInRow = true;
                for (int j = 0; j < i; j++) {
                    if (menu.slots.get(j).y == slot.y) {
                        firstInRow = false;
                        break;
                    }
                }
                if (!firstInRow) continue;
                int minX = slot.x, maxX = slot.x;
                for (int j = i + 1; j < menu.slots.size(); j++) {
                    Slot other = menu.slots.get(j);
                    if (other.y == slot.y) {
                        minX = Math.min(minX, other.x);
                        maxX = Math.max(maxX, other.x);
                    }
                }
                int y = topPos + slot.y + 19;
                Draw.line(graphics, leftPos + minX + 4, y, leftPos + maxX + 22, y,
                        Draw.argb(theme.accent(), light ? 0.28f : 0.34f));
                Draw.line(graphics, leftPos + minX + 18, y + 2, leftPos + maxX + 8, y + 2,
                        Draw.argb(theme.accent2(), 0.22f));
            }
        }

        // Slot wells are drawn after the rails but before vanilla draws item stacks.
        for (Slot slot : menu.slots) {
            int x = leftPos + slot.x - 1;
            int y = topPos + slot.y - 1;
            boolean hovered = mouseX >= x && mouseX < x + 18
                    && mouseY >= y && mouseY < y + 18;
            int slotRadius = crystal ? Math.max(4, radius) : Math.max(2, radius - 3);
            int top = Draw.argb(light ? 0xFFFFFF : theme.bgTop(),
                    hovered ? (light ? 0.92f : 0.76f) : (crystal ? 0.58f : 0.34f));
            int bottom = Draw.argb(theme.bgBottom(),
                    hovered ? 0.72f : (crystal ? 0.46f : 0.30f));
            Draw.roundGradient(graphics, x, y, 18, 18, slotRadius, top, bottom);
            Draw.outline(graphics, x, y, 18, 18, slotRadius,
                    Draw.argb(hovered ? theme.accent() : (light ? theme.accent2() : 0xFFFFFF),
                            hovered ? 0.96f : (crystal ? 0.42f : 0.24f)));
            if (crystal) {
                Draw.line(graphics, x + 4, y + 1, x + 13, y + 1,
                        Draw.argb(0xFFFFFF, light ? 0.58f : 0.28f));
            }
            if (hovered) {
                Draw.outline(graphics, x + 1, y + 1, 16, 16, Math.max(1, slotRadius - 1),
                        Draw.argb(theme.accent(), 0.52f));
            }
        }
    }
}
