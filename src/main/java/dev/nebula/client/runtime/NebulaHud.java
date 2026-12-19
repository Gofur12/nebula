package dev.nebula.client.runtime;

import dev.nebula.client.config.NebulaConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.phys.EntityHitResult;

import java.util.ArrayList;
import java.util.List;

/** Live, data-backed in-world HUD. Every row is populated from the current client player/world. */
public final class NebulaHud {
    private static final int CYAN = 0xFF54D9F4;

    private NebulaHud() {}

    public static void render(GuiGraphics g, net.minecraft.client.DeltaTracker tickCounter) {
        Minecraft mc = Minecraft.getInstance();
        NebulaConfig cfg = NebulaConfig.get();
        if (mc.player == null || mc.level == null || mc.options.hideGui) return;
        if (System.currentTimeMillis() < NebulaFeatureRuntime.damageFlashUntil()
                && NebulaFeatureRuntime.enabled("damage_tint")) {
            g.fill(0, 0, g.guiWidth(), g.guiHeight(), 0x22FF253F);
        }
        if (!cfg.hudEnabled) return;

        List<String> rows = new ArrayList<>();
        var p = mc.player;
        Inventory inv = p.getInventory();

        add(rows, "health_hud", "HP  " + one(p.getHealth()) + " / " + one(p.getMaxHealth()));
        add(rows, "absorption_hud", "ABS  " + one(p.getAbsorptionAmount()));
        add(rows, "armor_hud", "ARMOR  " + p.getArmorValue());
        add(rows, "hunger_hud", "HUNGER  " + p.getFoodData().getFoodLevel() + " / 20");
        add(rows, "saturation_display", "SATURATION  " + one(p.getFoodData().getSaturationLevel()));
        add(rows, "experience_hud", "XP  " + Math.round(p.experienceProgress * 100) + "%");
        add(rows, "level_display", "LEVEL  " + p.experienceLevel);
        addAny(rows, "XYZ  " + p.blockPosition().getX() + "  " + p.blockPosition().getY() + "  " + p.blockPosition().getZ(), "coordinates", "coordinates_hud", "coordinates_display");
        add(rows, "biome_display", "BIOME  " + biomeName(mc, p.blockPosition()));
        add(rows, "dimension_display", "DIM  " + mc.level.dimension().identifier());
        addAny(rows, "FACING  " + direction(p.getDirection()), "direction_hud", "facing_direction", "direction_indicator");
        double speed = Math.sqrt(p.getDeltaMovement().horizontalDistanceSqr()) * 20.0;
        addAny(rows, "SPEED  " + String.format(java.util.Locale.ROOT, "%.2f m/s", speed),
                "player_speed", "speedometer", "movement_speed");
        add(rows, "fps_display", "FPS  " + mc.getFps());
        int ping = NebulaFeatureRuntime.ping(mc);
        add(rows, "ping_display", "PING  " + (ping < 0 ? "—" : ping + " ms"));
        add(rows, "playtime_display", "SESSION  " + formatTime(NebulaFeatureRuntime.sessionTicks() / 20));
        add(rows, "inventory_status", "SLOTS  " + occupied(inv) + " / " + inv.getContainerSize());
        add(rows, "totem_counter", "TOTEMS  " + NebulaFeatureRuntime.count(inv, net.minecraft.world.item.Items.TOTEM_OF_UNDYING));
        add(rows, "golden_apple_counter", "GOLDEN APPLES  " + NebulaFeatureRuntime.count(inv, net.minecraft.world.item.Items.GOLDEN_APPLE));
        add(rows, "potion_counter", "POTIONS  " + NebulaFeatureRuntime.potionCount(inv));
        add(rows, "selected_item_display", "ITEM  " + p.getMainHandItem().getHoverName().getString());
        add(rows, "player_information_hud", "PLAYER  " + p.getName().getString() + "  ·  HP " + one(p.getHealth()) + "  ·  LVL " + p.experienceLevel);
        add(rows, "cps_counter", "CPS  L " + NebulaFeatureRuntime.leftCps() + "  /  R " + NebulaFeatureRuntime.rightCps());
        add(rows, "left_cps", "LEFT CPS  " + NebulaFeatureRuntime.leftCps());
        add(rows, "right_cps", "RIGHT CPS  " + NebulaFeatureRuntime.rightCps());
        add(rows, "sprint_status_hud", "SPRINT  " + (p.isSprinting() ? "ON" : "OFF"));
        add(rows, "sneak_status_hud", "SNEAK  " + (p.isShiftKeyDown() ? "ON" : "OFF"));
        addAny(rows, "FALL  " + one(p.fallDistance) + " blocks", "fall_distance", "fall_distance_display");
        addAny(rows, "VELOCITY  " + String.format(java.util.Locale.ROOT, "%.2f / %.2f / %.2f",
                p.getDeltaMovement().x, p.getDeltaMovement().y, p.getDeltaMovement().z),
                "velocity_display", "motion_information", "movement_statistics");

        if (!rows.isEmpty()) {
            int scale = Math.max(50, Math.min(200, cfg.hudScale));
            int rowH = Math.max(8, 12 * scale / 100);
            int pad = Math.max(5, 7 * scale / 100);
            int width = 0;
            for (String row : rows) width = Math.max(width, mc.font.width(row));
            width = Math.min(g.guiWidth() - 12, width + pad * 2);
            int height = rowH * rows.size() + pad * 2 + 13;
            boolean snap = cfg.moduleStates.getOrDefault("hud_snap_center", false);
            int x = snap ? Math.max(0, (g.guiWidth() - width) / 2)
                    : Math.max(0, Math.min(g.guiWidth() - width, cfg.hudX));
            int y = snap ? Math.max(0, (g.guiHeight() - height) / 2)
                    : Math.max(0, Math.min(g.guiHeight() - height, cfg.hudY));

            int alpha = cfg.hudTransparency * 220 / 100;
            boolean light = "light".equals(cfg.appearance);
            int textColor = light ? 0xFF282033 : (0xFF000000 | cfg.hudTextColor);
            int accentColor = 0xFF000000 | cfg.hudAccentColor;
            if (cfg.hudBackground) {
                drawGlassPanel(g, x, y, width, height, light, alpha, accentColor);
            }
            int headerColor = light ? 0xFF51436F : accentColor;
            g.drawString(mc.font, "NEBULA  /  LIVE STATUS", x + pad, y + 5, headerColor, true);
            int ty = y + 18;
            for (String row : rows) {
                g.drawString(mc.font, row, x + pad, ty, textColor, true);
                ty += rowH;
            }

            if (cfg.moduleStates.getOrDefault("hud_edit_mode", false)) {
                g.renderOutline(x, y, width, height, 0xFF54D9F4);
                g.fill(x, y - 2, x + Math.min(width, 88), y, 0xFF54D9F4);
                g.drawString(mc.font, "HUD EDIT MODE · use the editor preview to drag", x, Math.min(g.guiHeight() - 10, y + height + 3), CYAN, true);
            }
        }
        renderTargetPanel(g, mc);
        renderBlockTargetPanel(g, mc);
    }

    /** Passive target telemetry only: reads the entity already selected by Minecraft's crosshair. */
    private static void renderTargetPanel(GuiGraphics g, Minecraft mc) {
        boolean master = NebulaFeatureRuntime.enabled("target_hud");
        boolean showName = master || NebulaFeatureRuntime.enabled("target_name");
        boolean showHealth = master || NebulaFeatureRuntime.enabled("target_health");
        boolean showDistance = master || NebulaFeatureRuntime.enabled("target_distance");
        boolean showArmor = master || NebulaFeatureRuntime.enabled("target_armor");
        boolean showBar = master || NebulaFeatureRuntime.enabled("target_health_bar");
        boolean showCooldown = master || NebulaFeatureRuntime.enabled("attack_cooldown_indicator");
        boolean showAirborne = master || NebulaFeatureRuntime.enabled("critical_hit_indicator");
        boolean itemTelemetry = NebulaFeatureRuntime.enabled("item_highlight");
        if (!(showName || showHealth || showDistance || showArmor || showBar || showCooldown || showAirborne)
                && !itemTelemetry) return;
        if (!(mc.hitResult instanceof EntityHitResult entityHit)) return;
        if (entityHit.getEntity() instanceof net.minecraft.world.entity.item.ItemEntity item
                && NebulaFeatureRuntime.enabled("item_highlight")) {
            String label = "ITEM  " + item.getItem().getHoverName().getString() + " × " + item.getItem().getCount();
            drawCompactCard(g, mc, label, 0xFF79DFFF);
            return;
        }
        if (!(entityHit.getEntity() instanceof LivingEntity target)) return;

        List<String> lines = new ArrayList<>();
        if (showName) lines.add(target.getDisplayName().getString());
        if (showHealth) lines.add("HEALTH  " + one(target.getHealth()) + " / " + one(target.getMaxHealth()));
        if (showArmor) lines.add("ARMOR  " + target.getArmorValue());
        if (showDistance && mc.player != null) {
            lines.add("DISTANCE  " + String.format(java.util.Locale.ROOT, "%.1f m", mc.player.distanceTo(target)));
        }
        if (showCooldown && mc.player != null) {
            lines.add("ATTACK CHARGE  " + Math.round(mc.player.getAttackStrengthScale(0.0F) * 100) + "%");
        }
        if (showAirborne && mc.player != null) {
            boolean airborne = !mc.player.onGround() && mc.player.fallDistance > 0.0F
                    && !mc.player.isInWater() && !mc.player.isPassenger();
            lines.add("MOVEMENT  " + (airborne ? "AIRBORNE" : "GROUNDED"));
        }

        int pad = 7;
        int textWidth = 0;
        for (String line : lines) textWidth = Math.max(textWidth, mc.font.width(line));
        int width = Math.min(g.guiWidth() - 16, Math.max(116, textWidth + pad * 2));
        int barExtra = showBar ? 9 : 0;
        int height = pad * 2 + lines.size() * 10 + barExtra;
        int x = (g.guiWidth() - width) / 2;
        int y = Math.max(8, g.guiHeight() / 2 + 28);
        boolean light = "light".equals(NebulaConfig.get().appearance);
        drawGlassPanel(g, x, y, width, height, light, 205, light ? 0xFF7660B5 : 0xFF9C8BFF);
        int textColor = light ? 0xFF282033 : 0xFFF1F3FF;
        int ty = y + pad;
        for (String line : lines) {
            g.drawString(mc.font, mc.font.plainSubstrByWidth(line, width - pad * 2), x + pad, ty, textColor, true);
            ty += 10;
        }
        if (showBar) {
            int bx = x + pad, by = y + height - pad - 3, bw = width - pad * 2;
            float ratio = target.getMaxHealth() <= 0.0F ? 0.0F
                    : Math.max(0.0F, Math.min(1.0F, target.getHealth() / target.getMaxHealth()));
            g.fill(bx, by, bx + bw, by + 3, light ? 0xFFD9D2E4 : 0xFF30364A);
            g.fill(bx, by, bx + Math.round(bw * ratio), by + 3, 0xFF69D9A8);
        }
    }

    private static void renderBlockTargetPanel(GuiGraphics g, Minecraft mc) {
        if (!(mc.hitResult instanceof net.minecraft.world.phys.BlockHitResult hit) || mc.level == null) return;
        var state = mc.level.getBlockState(hit.getBlockPos());
        boolean block = NebulaFeatureRuntime.enabled("block_highlight");
        boolean container = NebulaFeatureRuntime.enabled("container_highlight") && state.hasBlockEntity();
        if (!block && !container) return;
        String label = (container ? "CONTAINER  " : "BLOCK  ") + state.getBlock().getName().getString()
                + "  ·  " + hit.getBlockPos().getX() + " " + hit.getBlockPos().getY() + " " + hit.getBlockPos().getZ();
        drawCompactCard(g, mc, label, 0xFF79DFFF);
    }

    private static void drawCompactCard(GuiGraphics g, Minecraft mc, String label, int accent) {
        int width = Math.min(g.guiWidth() - 16, mc.font.width(label) + 16);
        int x = (g.guiWidth() - width) / 2;
        int y = Math.max(8, g.guiHeight() / 2 + 42);
        boolean light = "light".equals(NebulaConfig.get().appearance);
        drawGlassPanel(g, x, y, width, 18, light, 218, accent);
        g.drawString(mc.font, mc.font.plainSubstrByWidth(label, width - 12), x + 6, y + 6,
                light ? 0xFF282033 : 0xFFF1F3FF, true);
    }

    /** Lightweight glass-like HUD surface built from a few fills; no blur or framebuffer pass. */
    private static void drawGlassPanel(GuiGraphics g, int x, int y, int width, int height,
                                       boolean light, int alpha, int accent) {
        int safeAlpha = Math.max(0, Math.min(230, alpha));
        int base = light ? 0xF4F0FA : 0x10182E;
        g.fill(x, y, x + width, y + height, (safeAlpha << 24) | base);
        int rimAlpha = Math.min(255, safeAlpha + 25);
        g.fill(x, y, x + width, y + 2, (rimAlpha << 24) | (accent & 0xFFFFFF));
        g.fill(x, y + 2, x + 1, y + height - 1, (rimAlpha << 24) | (accent & 0xFFFFFF));
        g.fill(x, y + height - 1, x + width, y + height, (Math.min(255, safeAlpha / 2) << 24) | 0xFFFFFF);
        g.fill(x + width - 1, y + 2, x + width, y + height - 1, (Math.min(255, safeAlpha / 2) << 24) | 0xFFFFFF);
    }

    private static void add(List<String> rows, String id, String value) {
        if (NebulaFeatureRuntime.enabled(id)) rows.add(value);
    }

    private static void addAny(List<String> rows, String value, String... ids) {
        for (String id : ids) {
            if (NebulaFeatureRuntime.enabled(id)) {
                rows.add(value);
                return;
            }
        }
    }

    private static String biomeName(Minecraft mc, BlockPos pos) {
        try {
            return mc.level.getBiome(pos).unwrapKey().map(ResourceKey::identifier).map(Object::toString).orElse("unknown");
        } catch (Exception ignored) {
            return "unknown";
        }
    }

    private static String direction(Direction direction) {
        return direction.getName().toUpperCase(java.util.Locale.ROOT);
    }

    private static String one(double value) {
        return String.format(java.util.Locale.ROOT, "%.1f", value);
    }

    private static String formatTime(long seconds) {
        long h = seconds / 3600;
        long m = (seconds % 3600) / 60;
        long s = seconds % 60;
        return h > 0 ? String.format(java.util.Locale.ROOT, "%d:%02d:%02d", h, m, s)
                : String.format(java.util.Locale.ROOT, "%02d:%02d", m, s);
    }

    private static int occupied(Inventory inventory) {
        int count = 0;
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (!inventory.getItem(i).isEmpty()) count++;
        }
        return count;
    }
}
