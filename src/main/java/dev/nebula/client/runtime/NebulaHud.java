package dev.nebula.client.runtime;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.ui.render.Draw;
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
    private static final int NEBULA_PURPLE = 0xFF9C7BFF;
    // HUD text changes at game speed, not render speed. Reuse the same rows between
    // refreshes so high-refresh/mobile rendering does not rebuild dozens of strings per frame.
    private static final List<String> HUD_ROWS = new ArrayList<>();
    private static long lastRowsRefreshNanos;
    private static Object cachedHudPlayer;
    private static Object cachedHudLevel;

    private NebulaHud() {}

    public static void render(GuiGraphics g, net.minecraft.client.DeltaTracker tickCounter) {
        int previousDrawQuality = Draw.quality;
        float previousDrawAlpha = Draw.alpha;
        try {
        Minecraft mc = Minecraft.getInstance();
        NebulaConfig cfg = NebulaConfig.get();
        if (mc.player == null || mc.level == null || mc.options.hideGui) return;
        if (System.currentTimeMillis() < NebulaFeatureRuntime.damageFlashUntil()
                && NebulaFeatureRuntime.enabled("damage_tint")) {
            g.fill(0, 0, g.guiWidth(), g.guiHeight(), 0x22FF253F);
        }
        renderVoice(g, mc);
        if (!cfg.hudEnabled) return;

        var p = mc.player;
        Inventory inv = p.getInventory();
        long nowNanos = System.nanoTime();
        boolean refreshRows = nowNanos - lastRowsRefreshNanos >= 100_000_000L
                || cachedHudPlayer != p || cachedHudLevel != mc.level;
        List<String> rows = HUD_ROWS;
        if (refreshRows) {
            rows.clear();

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
            lastRowsRefreshNanos = nowNanos;
            cachedHudPlayer = p;
            cachedHudLevel = mc.level;
        }

        if (!rows.isEmpty()) {
            int scale = Math.max(50, Math.min(200, cfg.hudScale));
            int rowH = Math.max(8, 12 * scale / 100);
            int pad = Math.max(5, 7 * scale / 100);
            int width = 0;
            for (String row : rows) width = Math.max(width, mc.font.width(row));
            width = Math.max(1, Math.min(Math.max(1, g.guiWidth() - 12), width + pad * 2));
            // On short/portrait displays, keep the entire HUD card on-screen vertically too.
            int availableHeight = Math.max(28, g.guiHeight() - 12);
            int maxRows = Math.max(0, (availableHeight - pad * 2 - 13) / rowH);
            List<String> visibleRows = rows;
            if (rows.size() > maxRows) {
                visibleRows = new ArrayList<>(rows.subList(0, Math.max(0, maxRows - 1)));
                if (maxRows > 0) visibleRows.add("… +" + (rows.size() - visibleRows.size()) + " more");
            }
            int height = Math.min(availableHeight, rowH * visibleRows.size() + pad * 2 + 13);
            boolean snap = cfg.moduleStates.getOrDefault("hud_snap_center", false);
            int x = snap ? Math.max(0, (g.guiWidth() - width) / 2)
                    : Math.max(0, Math.min(g.guiWidth() - width, cfg.hudX));
            int y = snap ? Math.max(0, (g.guiHeight() - height) / 2)
                    : Math.max(0, Math.min(g.guiHeight() - height, cfg.hudY));

            int alpha = cfg.hudTransparency * 220 / 100;
            int textColor = 0xFF000000 | cfg.hudTextColor;
            int accentColor = 0xFF000000 | cfg.hudAccentColor;
            if (cfg.hudBackground) {
                int glassTint = (alpha << 24) | 0x100B20;
                Draw.quality = Math.max(0, Math.min(2, cfg.quality));
                if (cfg.liquidGlass) {
                    Draw.glassRound(g, x, y, width, height, 9, glassTint);
                    Draw.glassOutline(g, x, y, width, height, 9, (Math.max(90, alpha) << 24) | 0x9C7BFF);
                } else {
                    Draw.roundGradient(g, x, y, width, height, 9,
                            (alpha << 24) | 0x211638, (alpha << 24) | 0x080510);
                    Draw.outline(g, x, y, width, height, 9, (Math.max(70, alpha) << 24) | 0x6F55B8);
                }
                Draw.roundGradient(g, x + 8, y + 2, Math.max(1, width - 16), 1, 1,
                        (Math.max(0, alpha / 3) << 24) | 0xFFFFFF,
                        (Math.max(0, alpha / 12) << 24) | 0x9C7BFF);
                g.fill(x + 2, y + 9, x + 3, y + height - 9, NEBULA_PURPLE);
            }
            int textMaxWidth = Math.max(1, width - pad * 2 - 2);
            String header = fitText(mc, "NEBULA  /  LIVE STATUS", textMaxWidth);
            g.drawString(mc.font, header, x + pad, y + 5, accentColor, true);
            int ty = y + 18;
            for (String row : visibleRows) {
                // Keep every dynamic HUD value inside the panel, even with long names/biomes/items.
                g.drawString(mc.font, fitText(mc, row, textMaxWidth), x + pad, ty, textColor, true);
                ty += rowH;
            }

            if (cfg.moduleStates.getOrDefault("hud_edit_mode", false)) {
                g.renderOutline(x, y, width, height, NEBULA_PURPLE);
                g.drawString(mc.font, "HUD EDIT MODE · use the editor preview to drag", x, Math.min(g.guiHeight() - 10, y + height + 3), NEBULA_PURPLE, true);
            }
        }
        renderTargetPanel(g, mc);
        renderBlockTargetPanel(g, mc);
        } finally {
            Draw.quality = previousDrawQuality;
            Draw.alpha = previousDrawAlpha;
        }
    }

    /** Passive target telemetry only: reads the entity already selected by Minecraft's crosshair. */
    /** Voice indicator is independent of the optional statistics HUD. */
    // Keep voice status and subtitles clear of the hotbar and survival HUD.

    private static void renderVoice(GuiGraphics g, Minecraft mc) {
        if (!dev.nebula.client.ai.NebulaAi.isEnabled()) return;
        var state = dev.nebula.client.ai.NebulaVoice.state();
        String sub = dev.nebula.client.ai.NebulaVoice.subtitle();
        if (state == dev.nebula.client.ai.NebulaVoice.VoiceState.OFF && sub.isEmpty()) return;
        String status = switch (state) {
            case OFF -> "Offline";
            case LISTENING -> "Listening";
            case TRANSCRIBING -> "Transcribing";
            case THINKING -> "Thinking";
            case SPEAKING -> "Speaking";
            case ERROR -> "Audio error";
        };
        int width = g.guiWidth(), height = g.guiHeight();
        if (width < 100 || height < 90) return;
        var theme = dev.nebula.client.theme.ThemeManager.current();
        boolean light = dev.nebula.client.theme.ThemeManager.LIGHT_ID.equals(theme.id());
        int orb = 36, ox = width - 6 - orb, cy = height / 2;
        boolean active = state == dev.nebula.client.ai.NebulaVoice.VoiceState.LISTENING
                || state == dev.nebula.client.ai.NebulaVoice.VoiceState.SPEAKING;
        int pulse = active && NebulaConfig.get().animations ? (int)(1 + Math.sin(System.currentTimeMillis() / 180.0)) : 0;
        int accent = theme.accent(), gradient = theme.accent2();
        int w = Math.min(148, width - orb - 18);
        if (w < 60) return;
        String cleanSubtitle = sub.replace('\n', ' ').replace('\r', ' ').trim();
        List<String> subtitleLines = new ArrayList<>();
        String remaining = cleanSubtitle;
        while (!remaining.isEmpty()) {
            String part = mc.font.plainSubstrByWidth(remaining, w - 12);
            if (part.isEmpty()) break;
            int cut = part.length();
            if (cut < remaining.length()) {
                int space = part.lastIndexOf(' ');
                if (space > 0) cut = space;
            }
            subtitleLines.add(remaining.substring(0, cut));
            remaining = remaining.substring(cut).trim();
        }
        // Keep only the latest two lines visible, never cover the crosshair.
        while (subtitleLines.size() > 2) subtitleLines.remove(0);
        int lineHeight = 10;
        int h = subtitleLines.isEmpty() ? 24 : 19 + subtitleLines.size() * lineHeight;
        int x = ox - 4 - w, y = cy - h / 2;
        boolean glass = dev.nebula.client.ui.render.LiquidBackdrop.draw(g, x, y, w, h, 8);
        float opacity = 1f - NebulaConfig.get().transparency / 100f;
        int base = light ? 0xFFFFFF : theme.bgTop();
        float alpha = glass ? (light ? 0.40f + 0.30f * opacity : 0.30f * opacity)
                            : (light ? 0.88f : 0.80f + 0.15f * opacity);
        Draw.round(g, x, y, w, h, 8, Draw.argb(base, alpha));
        Draw.outline(g, x, y, w, h, 8, Draw.argb(accent, 0.75f));
        Draw.round(g, ox, cy - orb / 2, orb, orb, 8, Draw.argb(base, 0.92f));
        Draw.outline(g, ox, cy - orb / 2, orb, orb, 8, Draw.argb(accent, 0.9f));
        Draw.roundGradient(g, ox + 4 - pulse / 2, cy - 4 - pulse / 2, 8 + pulse, 8 + pulse, 5,
                Draw.argb(accent, 1f), Draw.argb(gradient, 1f));
        boolean male = dev.nebula.client.ai.NebulaVoice.VOICE_MALE.equals(dev.nebula.client.ai.NebulaVoice.selectedVoice());
        var portrait = net.minecraft.resources.Identifier.fromNamespaceAndPath("nebula", "textures/gui/ai/" + (male ? "male" : "female") + ".png");
        // Head-only crop; keep the avatar inside the orb.
        int sourceWidth = male ? 45 : 46, sourceHeight = 80;
        int avatarHeight = Math.max(12, orb - 4);
        int avatarWidth = Math.min(orb - 2, avatarHeight * sourceWidth / dev.nebula.client.ai.NebulaPortrait.HEAD_HEIGHT);
        boolean animated = NebulaConfig.get().animations;
        long now = System.currentTimeMillis();
        int bob = animated ? (int)Math.round(Math.sin(now / 420.0) * 2.0) : 0;
        // State-specific portrait motion: lean toward input, pause to think,
        // and gently bounce while speaking. No extra textures or per-frame allocations.
        int lean = 0, nod = 0;
        if (animated) {
            switch (state) {
                case LISTENING -> lean = -2;
                case TRANSCRIBING, THINKING -> {
                    lean = 1;
                    nod = (int)Math.round(Math.sin(now / 700.0));
                }
                case SPEAKING -> nod = (int)Math.round(Math.sin(now / 160.0) * 2.0);
                default -> { }
            }
        }
        int ax = ox + (orb - avatarWidth) / 2 + lean, ay = cy - avatarHeight / 2 + bob + nod;
        dev.nebula.client.ai.NebulaPortrait.render(g, portrait, ax, ay, avatarWidth,
                avatarHeight, sourceWidth, sourceHeight, state, animated, now);
        dev.nebula.client.ai.NebulaFace.render(g, ax, ay, avatarWidth, avatarHeight,
                sourceWidth, sourceHeight, male, state, animated, now);
        // Small expression badge beside the portrait; keep the face unobscured.
        // All states remain distinguishable when animations are disabled.
        int badgeX = ox + orb - 7, badgeY = cy - orb / 2 - 3;
        int badgeColor = switch (state) {
            case LISTENING -> 0xFF61D9FF;
            case TRANSCRIBING, THINKING -> 0xFFFFC46B;
            case SPEAKING -> 0xFFB69AFF;
            case ERROR -> 0xFFFF687D;
            default -> 0xFF9292A8;
        };
        Draw.round(g, badgeX, badgeY, 10, 10, 4, Draw.argb(base, 0.95f));
        Draw.outline(g, badgeX, badgeY, 10, 10, 4, badgeColor);
        switch (state) {
            case LISTENING -> {
                g.fill(badgeX + 4, badgeY + 2, badgeX + 6, badgeY + 6, badgeColor);
                g.fill(badgeX + 3, badgeY + 6, badgeX + 7, badgeY + 7, badgeColor);
            }
            case THINKING, TRANSCRIBING -> {
                int dot = animated ? (int)((now / 250L) % 3L) : 1;
                for (int i = 0; i < 3; i++)
                    g.fill(badgeX + 2 + i * 2, badgeY + 4, badgeX + 3 + i * 2,
                            badgeY + 6, i == dot ? badgeColor : 0xFF796B55);
            }
            case SPEAKING -> {
                for (int i = 0; i < 3; i++) {
                    int waveHeight = animated ? 2 + (int)(3 * (0.5 + 0.5 * Math.sin(now / 120.0 + i))) : 3;
                    g.fill(badgeX + 2 + i * 2, badgeY + 5 - waveHeight / 2,
                            badgeX + 3 + i * 2, badgeY + 5 + waveHeight / 2, badgeColor);
                }
            }
            case ERROR -> {
                g.fill(badgeX + 4, badgeY + 2, badgeX + 6, badgeY + 5, badgeColor);
                g.fill(badgeX + 4, badgeY + 6, badgeX + 6, badgeY + 8, badgeColor);
            }
            default -> g.fill(badgeX + 3, badgeY + 4, badgeX + 7, badgeY + 6, badgeColor);
        }
        if (animated && state == dev.nebula.client.ai.NebulaVoice.VoiceState.SPEAKING) {
            int bars = 3;
            for (int i = 0; i < bars; i++) {
                int barHeight = 2 + (int)(3 * (0.5 + 0.5 * Math.sin(now / 110.0 + i * 1.7)));
                g.fill(ox + 10 + i * 5, cy + orb / 2 + 3 - barHeight,
                        ox + 12 + i * 5, cy + orb / 2 + 3, Draw.argb(accent, 1f));
            }
        }
        // A compact expression indicator beside the portrait. The portrait itself
        // remains a static texture until separate facial animation assets are supplied.
        if (state == dev.nebula.client.ai.NebulaVoice.VoiceState.SPEAKING) {
            var mood = dev.nebula.client.ai.NebulaExpression.current();
            int ex = ox - 13, ey = cy + 9;
            int ink = light ? 0xFF352347 : 0xFFF1E9FF;
            Draw.round(g, ex, ey, 12, 12, 5, Draw.argb(base, 0.95f));
            Draw.outline(g, ex, ey, 12, 12, 5, Draw.argb(accent, 0.85f));
            g.fill(ex + 3, ey + 3, ex + 5, ey + 5, ink);
            g.fill(ex + 7, ey + 3, ex + 9, ey + 5, ink);
            switch (mood) {
                case HAPPY, PLAYFUL -> {
                    g.fill(ex + 4, ey + 7, ex + 8, ey + 9, ink);
                    g.fill(ex + 3, ey + 6, ex + 4, ey + 8, ink);
                    g.fill(ex + 8, ey + 6, ex + 9, ey + 8, ink);
                }
                case CONCERNED -> {
                    g.fill(ex + 4, ey + 8, ex + 8, ey + 9, ink);
                    g.fill(ex + 5, ey + 7, ex + 7, ey + 8, ink);
                }
                case SURPRISED -> g.fill(ex + 5, ey + 6, ex + 7, ey + 9, ink);
                default -> g.fill(ex + 4, ey + 7, ex + 8, ey + 8, ink);
            }
        }
        // State-aware accent beneath the portrait, independent of the status badge.
        // Keep a static cue when animations are disabled.
        int cueY = cy + orb / 2 + 5;
        int cueX = ox + 5;
        int cueW = orb - 10;
        int cue = switch (state) {
            case LISTENING -> 0xFF61D9FF;
            case TRANSCRIBING, THINKING -> 0xFFFFC46B;
            case SPEAKING -> 0xFFB69AFF;
            case ERROR -> 0xFFFF687D;
            default -> 0xFF9292A8;
        };
        if (state != dev.nebula.client.ai.NebulaVoice.VoiceState.OFF && cueY + 3 < height) {
            g.fill(cueX, cueY, cueX + cueW, cueY + 2, 0x665A506E);
            int fill = cueW;
            if (animated && state != dev.nebula.client.ai.NebulaVoice.VoiceState.ERROR) {
                fill = Math.max(3, (int)(cueW * (0.5 + 0.5 * Math.sin(now / 240.0))));
            }
            g.fill(cueX, cueY, cueX + fill, cueY + 2, cue);
        }
        int text = light ? 0xFF211A35 : 0xFFF1E9FF;
        g.drawString(mc.font, fitText(mc, "NEBULA / " + status, w - 12), x + 6, y + 7, text, false);
        for (int i = 0; i < subtitleLines.size(); i++) {
            g.drawString(mc.font, subtitleLines.get(i), x + 6, y + 19 + i * lineHeight, text, false);
        }
    }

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
            drawCompactCard(g, mc, label, NEBULA_PURPLE);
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
        int width = Math.max(1, Math.min(Math.max(1, g.guiWidth() - 16), Math.max(116, textWidth + pad * 2)));
        int barExtra = showBar ? 9 : 0;
        int height = pad * 2 + lines.size() * 10 + barExtra;
        int x = Math.max(0, (g.guiWidth() - width) / 2);
        int y = Math.max(4, Math.min(Math.max(4, g.guiHeight() - height - 4), g.guiHeight() / 2 + 28));
        Draw.quality = Math.max(0, Math.min(2, NebulaConfig.get().quality));
        if (NebulaConfig.get().liquidGlass) {
            Draw.glassRound(g, x, y, width, height, 8, 0xC9101830);
            Draw.glassOutline(g, x, y, width, height, 8, 0xB39C7BFF);
        } else {
            Draw.roundGradient(g, x, y, width, height, 8, 0xD9211638, 0xD5080510);
            Draw.outline(g, x, y, width, height, 8, 0xB36F55B8);
        }
        int ty = y + pad;
        for (String line : lines) {
            g.drawString(mc.font, mc.font.plainSubstrByWidth(line, width - pad * 2), x + pad, ty, 0xFFF1F3FF, true);
            ty += 10;
        }
        if (showBar) {
            int bx = x + pad, by = y + height - pad - 3, bw = width - pad * 2;
            float ratio = target.getMaxHealth() <= 0.0F ? 0.0F
                    : Math.max(0.0F, Math.min(1.0F, target.getHealth() / target.getMaxHealth()));
            g.fill(bx, by, bx + bw, by + 3, 0xFF30364A);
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
        drawCompactCard(g, mc, label, NEBULA_PURPLE);
    }

    private static void drawCompactCard(GuiGraphics g, Minecraft mc, String label, int accent) {
        int width = Math.max(1, Math.min(Math.max(1, g.guiWidth() - 16), mc.font.width(label) + 16));
        int x = Math.max(0, (g.guiWidth() - width) / 2);
        int y = Math.max(4, Math.min(Math.max(4, g.guiHeight() - 22), g.guiHeight() / 2 + 42));
        Draw.quality = Math.max(0, Math.min(2, NebulaConfig.get().quality));
        if (NebulaConfig.get().liquidGlass) {
            Draw.glassRound(g, x, y, width, 18, 7, 0xC9101830);
            Draw.glassOutline(g, x, y, width, 18, 7, 0xA69C7BFF);
        } else {
            Draw.roundGradient(g, x, y, width, 18, 7, 0xD5101830, 0xD5080510);
            Draw.outline(g, x, y, width, 18, 7, 0xA66F55B8);
        }
        g.fill(x + 7, y + 5, x + 9, y + 13, accent);
        g.drawString(mc.font, fitText(mc, label, Math.max(1, width - 20)), x + 14, y + 6, 0xFFF1F3FF, true);
    }

    private static String fitText(Minecraft mc, String value, int maxWidth) {
        if (value == null || maxWidth <= 0) return "";
        if (mc.font.width(value) <= maxWidth) return value;
        String ellipsis = "…";
        int available = Math.max(1, maxWidth - mc.font.width(ellipsis));
        return mc.font.plainSubstrByWidth(value, available) + ellipsis;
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
