package dev.nebula.client.mixin;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.theme.Theme;
import dev.nebula.client.theme.ThemeManager;
import dev.nebula.client.ui.render.Draw;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Shared skin pass for handled screens. It paints after each screen-specific
 * background and before Minecraft renders slot contents and item stacks.
 */
@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {
    @Shadow protected int leftPos;
    @Shadow protected int topPos;
    @Shadow protected int imageWidth;
    @Shadow protected int imageHeight;
    @Shadow @Final protected AbstractContainerMenu menu;

    private static void nebula$panel(GuiGraphics g, int x, int y, int w, int h,
                                     int top, int bottom, int accent, int accent2,
                                     boolean crystal) {
        if (w < 2 || h < 2) return;
        int cut = crystal ? 6 : 3;
        for (int row = 0; row < h; row++) {
            int inset = row < cut ? cut - row : row >= h - cut ? row - (h - cut - 1) : 0;
            int width = w - inset * 2;
            if (width > 0) Draw.rect(g, x + inset, y + row, width, 1,
                    Draw.lerp(top, bottom, row / (float) Math.max(1, h - 1)));
        }
        Draw.line(g, x + cut, y, x + w - cut, y, Draw.argb(0xFFFFFF, crystal ? 0.78f : 0.62f));
        Draw.line(g, x, y + cut, x, y + h - cut, Draw.argb(accent, 0.92f));
        Draw.line(g, x + cut, y + h, x + w - cut, y + h, Draw.argb(accent2, 0.92f));
        Draw.line(g, x + w, y + cut, x + w, y + h - cut, Draw.argb(accent2, 0.88f));
        if (!crystal) {
            Draw.line(g, x + 8, y + 2, x + w - 8, y + 2, Draw.argb(0xFFFFFF, 0.36f));
            Draw.line(g, x + 4, y + h / 2, x + 4, y + h / 2 + 4, Draw.argb(accent, 0.86f));
        } else {
            Draw.line(g, x + cut + 2, y + 2, x + w / 2, y + 2, Draw.argb(0xFFFFFF, 0.48f));
        }
    }


    /** Hand-drawn surface detailing: faceted glass for Crystal Wave, circuit rails for Aurora Bar. */
    private void nebula$drawSurfaceOrnaments(GuiGraphics g, int accent, int accent2,
                                              boolean crystal) {
        int x = leftPos, y = topPos, w = imageWidth, h = imageHeight;
        if (w < 40 || h < 36) return;
        if (crystal) {
            int shine = Draw.argb(0xFFFFFF, 0.30f);
            int facet = Draw.argb(accent2, 0.46f);
            // Cut-glass corner facets; kept outside the slot field.
            Draw.line(g, x + 7, y + 17, x + 25, y + 5, shine);
            Draw.line(g, x + 25, y + 5, x + 39, y + 5, facet);
            Draw.line(g, x + w - 7, y + 17, x + w - 25, y + 5, shine);
            Draw.line(g, x + w - 25, y + 5, x + w - 39, y + 5, facet);
            Draw.line(g, x + 7, y + h - 17, x + 23, y + h - 5, facet);
            Draw.line(g, x + w - 7, y + h - 17, x + w - 23, y + h - 5, facet);
            Draw.line(g, x + 12, y + 20, x + 19, y + 15, Draw.argb(0xFFFFFF, 0.18f));
            Draw.line(g, x + w - 12, y + 20, x + w - 19, y + 15, Draw.argb(0xFFFFFF, 0.18f));
            // A pair of offset wave rails makes the glass silhouette feel layered.
            Draw.line(g, x + 31, y + 3, x + w / 2 - 15, y + 3, Draw.argb(accent, 0.44f));
            Draw.line(g, x + w / 2 + 15, y + 3, x + w - 31, y + 3, Draw.argb(accent2, 0.44f));
        } else {
            int railA = Draw.argb(accent, 0.88f);
            int railB = Draw.argb(accent2, 0.88f);
            // Angular edge bus-lines and short circuit terminals.
            Draw.line(g, x + 8, y + 6, x + 8, y + 18, railA);
            Draw.line(g, x + 8, y + 18, x + 20, y + 18, railA);
            Draw.rect(g, x + 18, y + 16, 4, 4, railA);
            Draw.line(g, x + w - 8, y + 6, x + w - 8, y + 18, railB);
            Draw.line(g, x + w - 8, y + 18, x + w - 20, y + 18, railB);
            Draw.rect(g, x + w - 22, y + 16, 4, 4, railB);
            Draw.line(g, x + 12, y + h - 7, x + 30, y + h - 7, Draw.argb(accent, 0.46f));
            Draw.line(g, x + w - 30, y + h - 7, x + w - 12, y + h - 7, Draw.argb(accent2, 0.46f));
            Draw.rect(g, x + 30, y + h - 8, 3, 3, railA);
            Draw.rect(g, x + w - 33, y + h - 8, 3, 3, railB);
        }
    }


    /** Screen-family ornaments: each container reads as its own object, not a generic card. */
    private void nebula$drawContainerIdentity(GuiGraphics g, int accent, int accent2,
                                               boolean crystal, String kind) {
        int x = leftPos, y = topPos, w = imageWidth;
        int rail = crystal ? 0xFFFFFFFF : accent;
        int dark = crystal ? 0xFF17102D : 0xFF090719;
        if (kind.contains("Chest") || kind.contains("Shulker")) {
            Draw.round(g, x + 3, y + 2, w - 6, 13, crystal ? 5 : 2, Draw.argb(accent, 0.30f));
            Draw.line(g, x + 5, y + 14, x + w - 5, y + 14, Draw.argb(accent2, 0.95f));
            Draw.rect(g, x + w / 2 - 4, y + 10, 8, 6, Draw.argb(dark, 0.92f));
            Draw.outline(g, x + w / 2 - 4, y + 10, 8, 6, crystal ? 2 : 0, Draw.argb(rail, 0.88f));
            Draw.rect(g, x + w / 2 - 1, y + 11, 2, 3, Draw.argb(accent2, 1f));
            if (kind.contains("Shulker")) {
                Draw.line(g, x + 10, y + 4, x + 18, y + 11, Draw.argb(accent2, 0.95f));
                Draw.line(g, x + w - 10, y + 4, x + w - 18, y + 11, Draw.argb(accent, 0.95f));
                Draw.line(g, x + 14, y + 3, x + w - 14, y + 3, Draw.argb(rail, 0.75f));
            } else {
                Draw.line(g, x + 8, y + 5, x + 13, y + 5, Draw.argb(rail, 0.85f));
                Draw.line(g, x + w - 13, y + 5, x + w - 8, y + 5, Draw.argb(rail, 0.85f));
            }
        } else if (kind.contains("Furnace") || kind.contains("Smoker") || kind.contains("Blast")) {
            int cx = x + w / 2;
            Draw.round(g, cx - 12, y + 3, 24, 12, crystal ? 5 : 1, Draw.argb(dark, 0.90f));
            Draw.outline(g, cx - 12, y + 3, 24, 12, crystal ? 5 : 1, Draw.argb(accent, 0.96f));
            Draw.rect(g, cx - 6, y + 7, 12, 4, Draw.argb(accent2, 0.62f));
            Draw.line(g, x + 5, y + 5, x + 5, y + 15, Draw.argb(accent, 0.8f));
            Draw.line(g, x + w - 5, y + 5, x + w - 5, y + 15, Draw.argb(accent2, 0.8f));
        } else if (kind.contains("Grindstone")) {
            int cx = x + w / 2;
            Draw.round(g, cx - 10, y + 2, 20, 15, crystal ? 7 : 2, Draw.argb(dark, 0.92f));
            Draw.outline(g, cx - 9, y + 3, 18, 13, crystal ? 6 : 1, Draw.argb(accent, 0.96f));
            Draw.round(g, cx - 5, y + 6, 10, 7, 4, Draw.argb(accent2, 0.70f));
            Draw.line(g, cx - 15, y + 17, cx + 15, y + 17, Draw.argb(rail, 0.9f));
        } else if (kind.contains("Smithing")) {
            int cx = x + w / 2;
            Draw.line(g, cx, y + 1, cx + 9, y + 8, Draw.argb(accent2, 0.98f));
            Draw.line(g, cx + 9, y + 8, cx, y + 16, Draw.argb(rail, 0.98f));
            Draw.line(g, cx, y + 16, cx - 9, y + 8, Draw.argb(accent, 0.98f));
            Draw.line(g, cx - 9, y + 8, cx, y + 1, Draw.argb(rail, 0.98f));
            Draw.rect(g, cx - 2, y + 6, 4, 4, Draw.argb(dark, 0.92f));
        } else if (kind.contains("Anvil")) {
            int cx = x + w / 2;
            Draw.rect(g, cx - 16, y + 4, 32, 4, Draw.argb(accent, 0.72f));
            Draw.rect(g, cx - 10, y + 8, 20, 4, Draw.argb(dark, 0.92f));
            Draw.line(g, cx - 15, y + 4, cx + 15, y + 4, Draw.argb(rail, 0.95f));
            Draw.line(g, cx, y + 12, cx, y + 17, Draw.argb(accent2, 0.90f));
        } else if (kind.contains("Enchant")) {
            int cx = x + w / 2;
            Draw.line(g, cx, y + 2, cx + 5, y + 8, Draw.argb(accent2, 0.95f));
            Draw.line(g, cx + 5, y + 8, cx, y + 14, Draw.argb(rail, 0.95f));
            Draw.line(g, cx, y + 14, cx - 5, y + 8, Draw.argb(accent, 0.95f));
            Draw.line(g, cx - 5, y + 8, cx, y + 2, Draw.argb(rail, 0.95f));
            Draw.line(g, x + 8, y + 8, x + w - 8, y + 8, Draw.argb(accent, 0.45f));
        } else if (kind.contains("Brewing")) {
            for (int i = -1; i <= 1; i++) {
                int bx = x + w / 2 + i * 12 - 3;
                Draw.rect(g, bx + 1, y + 3, 4, 3, Draw.argb(rail, 0.9f));
                Draw.round(g, bx, y + 6, 6, 9, crystal ? 2 : 0, Draw.argb(accent2, 0.56f));
                Draw.outline(g, bx, y + 6, 6, 9, crystal ? 2 : 0, Draw.argb(rail, 0.8f));
            }
        } else if (kind.contains("Hopper") || kind.contains("Dispenser") || kind.contains("Dropper")) {
            int cx = x + w / 2;
            Draw.line(g, cx - 11, y + 3, cx + 11, y + 3, Draw.argb(rail, 0.9f));
            Draw.line(g, cx - 11, y + 3, cx, y + 14, Draw.argb(accent, 0.95f));
            Draw.line(g, cx + 11, y + 3, cx, y + 14, Draw.argb(accent2, 0.95f));
            Draw.line(g, cx - 4, y + 14, cx + 4, y + 14, Draw.argb(rail, 0.9f));
        } else if (kind.contains("Stonecutter")) {
            int cx = x + w / 2;
            Draw.line(g, cx - 13, y + 16, cx + 13, y + 16, Draw.argb(rail, 0.96f));
            Draw.line(g, cx - 9, y + 15, cx, y + 2, Draw.argb(accent, 0.98f));
            Draw.line(g, cx, y + 2, cx + 9, y + 15, Draw.argb(accent2, 0.98f));
            Draw.line(g, cx, y + 2, cx, y + 16, Draw.argb(rail, 0.84f));
        } else if (kind.contains("Loom")) {
            int cx = x + w / 2;
            Draw.round(g, cx - 14, y + 2, 28, 15, crystal ? 4 : 1, Draw.argb(dark, 0.90f));
            for (int i = -2; i <= 2; i++) {
                Draw.line(g, cx + i * 5, y + 4, cx + i * 5, y + 15, Draw.argb(i % 2 == 0 ? accent : accent2, 0.88f));
            }
            Draw.line(g, cx - 14, y + 8, cx + 14, y + 8, Draw.argb(rail, 0.92f));
        } else if (kind.contains("Cartography")) {
            int cx = x + w / 2;
            Draw.round(g, cx - 13, y + 2, 26, 15, crystal ? 4 : 1, Draw.argb(dark, 0.90f));
            Draw.line(g, cx - 9, y + 5, cx - 2, y + 8, Draw.argb(accent, 0.96f));
            Draw.line(g, cx - 2, y + 8, cx + 4, y + 4, Draw.argb(accent2, 0.96f));
            Draw.line(g, cx + 4, y + 4, cx + 10, y + 10, Draw.argb(rail, 0.96f));
            Draw.line(g, cx - 8, y + 13, cx + 8, y + 13, Draw.argb(accent, 0.68f));
        } else {
            Draw.line(g, x + 7, y + 4, x + w - 7, y + 4, Draw.argb(rail, crystal ? 0.66f : 0.42f));
            Draw.rect(g, x + 5, y + 7, 2, 5, Draw.argb(accent, 0.86f));
            Draw.rect(g, x + w - 7, y + 7, 2, 5, Draw.argb(accent2, 0.86f));
        }
    }


    /** Adds separate physical work/storage bays around each screen's native slot groups. */
    private void nebula$drawSlotCluster(GuiGraphics g, int axisCut, boolean vertical,
                                        boolean first, int accent, int accent2,
                                        int panelTop, int panelBottom, boolean crystal) {
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE;
        for (Slot slot : menu.slots) {
            int coordinate = vertical ? slot.y : slot.x;
            boolean selected = first ? coordinate < axisCut : coordinate >= axisCut;
            if (!selected) continue;
            minX = Math.min(minX, slot.x);
            minY = Math.min(minY, slot.y);
            maxX = Math.max(maxX, slot.x + 16);
            maxY = Math.max(maxY, slot.y + 16);
        }
        if (minX == Integer.MAX_VALUE) return;
        int x = leftPos + minX - 5, y = topPos + minY - 5;
        int w = maxX - minX + 10, h = maxY - minY + 10;
        nebula$panel(g, x, y, w, h, panelTop, panelBottom, accent, accent2, crystal);
        Draw.line(g, x + 7, y + 2, x + Math.max(7, w - 7), y + 2,
                Draw.argb(0xFFFFFF, crystal ? 0.60f : 0.38f));
        Draw.line(g, x + 3, y + h / 2, x + 3, y + h / 2 + 5,
                Draw.argb(accent, 0.84f));
    }

    private void nebula$drawFamilySlotBays(GuiGraphics g, String kind, int accent,
                                            int accent2, int panelTop, int panelBottom,
                                            boolean crystal) {
        int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE;
        int minY = Integer.MAX_VALUE, maxY = Integer.MIN_VALUE;
        java.util.TreeSet<Integer> rows = new java.util.TreeSet<>();
        java.util.TreeSet<Integer> columns = new java.util.TreeSet<>();
        for (Slot slot : menu.slots) {
            minX = Math.min(minX, slot.x);
            maxX = Math.max(maxX, slot.x);
            minY = Math.min(minY, slot.y);
            maxY = Math.max(maxY, slot.y);
            rows.add(slot.y);
            columns.add(slot.x);
        }
        if (rows.size() < 2 || columns.size() < 2) return;

        if (kind.contains("Chest") || kind.contains("Shulker")) {
            int split = minY, largestGap = -1;
            Integer previous = null;
            for (int row : rows) {
                if (previous != null && row - previous > largestGap) {
                    largestGap = row - previous;
                    split = row;
                }
                previous = row;
            }
            nebula$drawSlotCluster(g, split, true, true, accent, accent2,
                    panelTop, panelBottom, crystal);
            nebula$drawSlotCluster(g, split, true, false, accent, accent2,
                    panelTop, panelBottom, crystal);
        } else if (kind.contains("Furnace") || kind.contains("Smoker")
                || kind.contains("Blast") || kind.contains("Anvil")
                || kind.contains("Grindstone") || kind.contains("Smithing")
                || kind.contains("Enchant") || kind.contains("Brewing")
                || kind.contains("Stonecutter") || kind.contains("Cartography")
                || kind.contains("Loom")) {
            int split = (minX + maxX) / 2;
            nebula$drawSlotCluster(g, split, false, true, accent, accent2,
                    panelTop, panelBottom, crystal);
            nebula$drawSlotCluster(g, split, false, false, accent, accent2,
                    panelTop, panelBottom, crystal);
        }
    }

    @Inject(method = "render", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;renderBg(Lnet/minecraft/client/gui/GuiGraphics;FII)V",
            shift = At.Shift.AFTER
    ))
    private void nebula$skinHandledScreens(GuiGraphics graphics, int mouseX, int mouseY,
                                           float partialTick, CallbackInfo ci) {
        if (((Object) this) instanceof InventoryScreen || ((Object) this) instanceof CreativeModeInventoryScreen) return;
        NebulaConfig config = NebulaConfig.get();
        if (config == null || !config.menuSkin || !config.inventorySkinEnabled) return;
        // Vanilla containers use the bundled diorama; modded ones keep this vector skin.
        if (getClass().getName().startsWith("net.minecraft.")) return;

        Theme theme = ThemeManager.current();
        boolean light = ThemeManager.LIGHT_ID.equals(theme.id());
        boolean crystal = config.inventorySkinStyle == 1;
        int previousDrawQuality = Draw.quality;
        float previousDrawAlpha = Draw.alpha;
        Draw.quality = config.quality;
        Draw.alpha = 1.0f;
        try {

        int chassisTop = Draw.argb(light ? 0xF8F6FF : theme.bgTop(), 0.97f);
        int chassisBottom = Draw.argb(light ? 0xE4DFF2 : theme.bgBottom(), 0.96f);
        int panelTop = Draw.argb(light ? 0xFFFFFF : theme.bgTop(), crystal ? 0.88f : 0.76f);
        int panelBottom = Draw.argb(light ? 0xEAE5F8 : theme.bgBottom(), crystal ? 0.82f : 0.66f);

        // Replace the vanilla texture within its original dimensions. Titles, labels,
        // slot coordinates, item rendering and click handling remain native.
        nebula$panel(graphics, leftPos, topPos, imageWidth, imageHeight,
                chassisTop, chassisBottom, theme.accent(), theme.accent2(), crystal);
        dev.nebula.client.ui.render.MenuSkin.drawPanelTexture(graphics, leftPos + 1, topPos + 1,
                imageWidth - 2, imageHeight - 2, config.inventorySkinStyle, crystal ? 0.28f : 0.34f);
        nebula$drawSurfaceOrnaments(graphics, theme.accent(), theme.accent2(), crystal);

        String screenKind = ((Object) this).getClass().getSimpleName();
        // Container-specific vector identity remains layered over the shared material texture.
        nebula$drawContainerIdentity(graphics, theme.accent(), theme.accent2(), crystal, screenKind);

        // Frame the full dynamic slot grid: works with single/double chests and
        // other handled screens without hard-coded menu dimensions.
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE;
        for (Slot slot : menu.slots) {
            minX = Math.min(minX, slot.x);
            minY = Math.min(minY, slot.y);
            maxX = Math.max(maxX, slot.x + 16);
            maxY = Math.max(maxY, slot.y + 16);
        }
        if (minX != Integer.MAX_VALUE) {
            int pad = 7;
            int bayX = leftPos + minX - pad;
            int bayY = topPos + minY - pad;
            int bayW = maxX - minX + pad * 2;
            int bayH = maxY - minY + pad * 2;
            nebula$panel(graphics, bayX, bayY, bayW, bayH,
                    panelTop, panelBottom, theme.accent(), theme.accent2(), crystal);
            dev.nebula.client.ui.render.MenuSkin.drawPanelTexture(graphics, bayX + 1, bayY + 1,
                    bayW - 2, bayH - 2, config.inventorySkinStyle, 0.14f);
        }

        nebula$drawFamilySlotBays(graphics, screenKind, theme.accent(), theme.accent2(),
                panelTop, panelBottom, crystal);

        // Draw angular glass slot wells underneath the vanilla item stacks.
        for (Slot slot : menu.slots) {
            int x = leftPos + slot.x - 1;
            int y = topPos + slot.y - 1;
            boolean hovered = mouseX >= x && mouseX < x + 18 && mouseY >= y && mouseY < y + 18;
            int top = Draw.argb(light ? 0xFFFFFF : theme.bgTop(),
                    hovered ? 0.98f : (crystal ? 0.72f : 0.58f));
            int bottom = Draw.argb(theme.bgBottom(), hovered ? 0.88f : 0.52f);
            nebula$panel(graphics, x, y, 18, 18, top, bottom,
                    theme.accent(), theme.accent2(), crystal);
            dev.nebula.client.ui.render.MenuSkin.drawSlotTexture(graphics, x, y, 18, config.inventorySkinStyle, hovered ? 0.84f : 0.62f);
            Draw.line(graphics, x + 3, y + 1, x + 14, y + 1,
                    Draw.argb(0xFFFFFF, hovered ? 0.88f : 0.56f));
            if (hovered) Draw.line(graphics, x + 2, y + 4, x + 2, y + 13,
                    Draw.argb(theme.accent2(), 0.98f));
        }
        } finally {
            Draw.quality = previousDrawQuality;
            Draw.alpha = previousDrawAlpha;
        }
    }

    /** Local slot interactions: the original Soundify inventory hooks were not ported. */
    @org.spongepowered.asm.mixin.injection.Inject(method = "slotClicked", at = @org.spongepowered.asm.mixin.injection.At("HEAD"), require = 0)
    private void nebula$soundifySlotClick(net.minecraft.world.inventory.Slot slot, int slotId, int button,
            net.minecraft.world.inventory.ClickType type, org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
        if (slot == null || type == null) return;
        String cue = switch (type) {
            case QUICK_MOVE -> "inventory_transfer_out";
            case SWAP -> "swap_slot";
            case THROW -> "drop_item";
            case QUICK_CRAFT -> "inventory_distribute";
            case PICKUP_ALL -> "inventory_collect";
            default -> "place_inventory_slot";
        };
        com.soundify.sound.SoundifyPlayback.inventory(cue, 1.0F, 0.7F);
    }
}
