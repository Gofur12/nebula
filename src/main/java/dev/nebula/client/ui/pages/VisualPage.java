package dev.nebula.client.ui.pages;

import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;
import dev.nebula.client.ui.render.Draw;
import dev.nebula.client.visual.cosmetic.CosmeticAssetManager;
import dev.nebula.client.visual.cosmetic.CosmeticLoadoutManager;
import dev.nebula.client.visual.cosmetic.CosmeticRenderLayer;
import dev.nebula.client.visual.cosmetic.CosmeticTransform;
import dev.nebula.client.visual.cosmetic.CosmeticTransformStore;
import dev.nebula.client.visual.sky.CustomSkyAssets;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;

/** Dedicated home for independently configured visual features. */
public final class VisualPage {
    private VisualPage() {}

    public static void render(Ui ui, UiState st, int x, int y, int w, int h) {
        renderHub(ui, st, x, y, w, h);
    }

    private static void renderHub(Ui ui, UiState st, int x, int y, int w, int h) {
        String id = "scroll:visual";
        int top = ui.beginScroll(id, x, y, w, h);
        int px = x + 4, pw = w - 14, cy = top + 2;
        cy = ui.section("Visual Modules", px, cy, pw);
        cy = ui.paragraph("Each visual feature now has its own page and independent settings.",
                px + 2, cy, pw - 4, Ui.DIM);
        cy += 8;
        if (ui.button("visual:open:cosmetics", px, cy, pw, 34, "Cosmetics  ·  Player items & trails", true))
            st.page = dev.nebula.client.ui.Page.COSMETICS;
        cy += 40;
        if (ui.button("visual:open:sky", px, cy, pw, 34, "Custom Sky  ·  PNG, animation & stars", true))
            st.page = dev.nebula.client.ui.Page.CUSTOM_SKY;
        cy += 40;
        if (ui.button("visual:open:cyberspace", px, cy, pw, 34, "Cyberspace  ·  Digital sky & floor", true))
            st.page = dev.nebula.client.ui.Page.CYBERSPACE;
        cy += 40;
        if (ui.button("visual:open:shockwave", px, cy, pw, 34, "Shockwave  ·  Landing impact effect", true))
            st.page = dev.nebula.client.ui.Page.SHOCKWAVE;
        cy += 42;
        ui.endScroll(id, x, y, w, h, cy);
    }

    public static void render(Ui ui, UiState st, dev.nebula.client.ui.Page page,
                              int x, int y, int w, int h) {
        String id = "scroll:visual:" + page.name().toLowerCase(java.util.Locale.ROOT);
        int top = ui.beginScroll(id, x, y, w, h);
        int px = x + 4, pw = w - 14, cy = top + 2;
        int colorW = Math.max(54, (pw - 12) / 2);

        if (page == dev.nebula.client.ui.Page.COSMETICS) {
        // Cosmetic catalog: choose an attachment slot, search assets, and equip any item.
        cy = ui.section("Cosmetic", px, cy, pw);
        var visualConfig = dev.nebula.client.config.NebulaConfig.get();
        ui.text("Cosmetic rendering", px + 3, cy + 2, Ui.TEXT);
        boolean cosmeticsBefore = visualConfig.cosmeticsEnabled;
        visualConfig.cosmeticsEnabled = ui.toggle("visual:cosmetic:enabled",
                px + pw - 28, cy, visualConfig.cosmeticsEnabled);
        if (cosmeticsBefore != visualConfig.cosmeticsEnabled) {
            dev.nebula.client.config.NebulaConfig.save();
            st.toast(visualConfig.cosmeticsEnabled ? "Cosmetics enabled" : "Cosmetics disabled", false);
        }
        cy += 21;
        if (ui.button("visual:cosmetic:reload", px + pw - 82, cy, 78, 18, "Reload", true)) {
            int loaded = CosmeticAssetManager.reload();
            st.toast("Loaded " + loaded + " cosmetic(s)"
                    + (CosmeticAssetManager.errors().isEmpty() ? ""
                    : " · " + CosmeticAssetManager.errors().size() + " rejected"),
                    loaded == 0 && !CosmeticAssetManager.errors().isEmpty());
        }
        cy += 23;
        var player = Minecraft.getInstance().player;
        var assets = CosmeticAssetManager.assets();
        if (player == null) {
            cy = ui.paragraph("Enter a world to equip cosmetics on your player.", px + 2, cy, pw - 4, Ui.DIM);
        } else {
            ui.text("Choose attachment slot", px + 3, cy, Ui.TEXT);
            cy += 17;
            var slots = CosmeticLoadoutManager.Slot.values();
            int slotGap = 4;
            int slotW = (pw - slotGap * 2) / 3;
            for (int i = 0; i < slots.length; i++) {
                var slot = slots[i];
                int col = i % 3;
                int row = i / 3;
                String label = slot.name().replace('_', ' ');
                boolean selectedSlot = st.cosmeticSelectedSlot == slot;
                if (ui.button("visual:cosmetic:slot:" + slot.name(),
                        px + col * (slotW + slotGap), cy + row * 22, slotW, 19,
                        label, selectedSlot)) {
                    st.cosmeticSelectedSlot = slot;
                }
            }
            cy += 48;

            var selectedSlot = st.cosmeticSelectedSlot == null
                    ? CosmeticLoadoutManager.Slot.HEAD : st.cosmeticSelectedSlot;
            String equippedId = CosmeticLoadoutManager.get(player.getUUID(), selectedSlot);
            var equippedAsset = assets.stream().filter(a -> a.id().equals(equippedId)).findFirst().orElse(null);
            ui.card(px, cy, pw, 38, 7, equippedAsset != null);
            ui.text("Equipped: " + (equippedAsset == null ? "Empty" : equippedAsset.name()),
                    px + 8, cy + 6, equippedAsset == null ? Ui.DIM : Ui.TEXT);
            ui.text(selectedSlot.name().replace('_', ' '), px + 8, cy + 21, Ui.DIM);
            if (ui.button("visual:cosmetic:unequip", px + pw - 76, cy + 9, 68, 20, "Unequip", false)
                    && equippedId != null) {
                if (CosmeticLoadoutManager.set(player.getUUID(), selectedSlot, null)) {
                    st.toast("Cosmetic removed", false);
                } else st.toast("Could not save cosmetic loadout", true);
            }
            cy += 44;

            var previewAsset = assets.stream()
                    .filter(a -> a.id().equals(st.cosmeticPreviewId)).findFirst()
                    .orElse(equippedAsset != null ? equippedAsset : (assets.isEmpty() ? null : assets.get(0)));
            if (previewAsset != null) {
                st.cosmeticPreviewId = previewAsset.id();
                cy = ui.section("3D Cosmetic Preview", px, cy, pw);
                renderCosmeticGeometryPreview(ui, st, player, selectedSlot, px, cy, pw, 150, previewAsset);
                cy += 156;
                ui.text(ui.fit(previewAsset.name() + " · " + selectedSlot.name().replace('_', ' '), pw - 8),
                        px + 4, cy, Ui.TEXT);
                cy += 18;
                ui.text("Preview only · Equip to apply to your player", px + 4, cy, Ui.DIM);
                cy += 20;
                cy = placementControls(ui, st, px, cy, pw, previewAsset);
            }

            ui.text("Cosmetic catalog · " + assets.size() + " item(s)", px + 3, cy, Ui.TEXT);
            cy += 16;
            StringBuilder search = ui.textBuffer("visual:cosmetic:search");
            if (!search.toString().equals(st.cosmeticSearch)) {
                st.cosmeticSearch = search.toString();
            }
            ui.textField("visual:cosmetic:search", px + 2, cy, pw - 4, 20, "Search cosmetics...");
            cy += 25;

            String filter = st.cosmeticSearch == null ? "" : st.cosmeticSearch.trim().toLowerCase(java.util.Locale.ROOT);
            var filtered = assets.stream()
                    .filter(a -> filter.isEmpty()
                            || a.name().toLowerCase(java.util.Locale.ROOT).contains(filter)
                            || a.author().toLowerCase(java.util.Locale.ROOT).contains(filter)
                            || a.id().toLowerCase(java.util.Locale.ROOT).contains(filter))
                    .toList();
            if (filtered.isEmpty()) {
                cy = ui.paragraph(assets.isEmpty()
                        ? "No valid cosmetics found. Add Bedrock cosmetic JSON files to " + CosmeticAssetManager.directory() + "."
                        : "No cosmetics match your search.", px + 3, cy, pw - 6, Ui.DIM);
            } else {
                for (var asset : filtered) {
                    boolean equipped = asset.id().equals(equippedId);
                    boolean previewing = asset.id().equals(st.cosmeticPreviewId);
                    ui.card(px, cy, pw, 43, 7, previewing || equipped);
                    ui.text(ui.fit(asset.name(), pw - 154), px + 8, cy + 6, Ui.TEXT);
                    ui.text(ui.fit("By " + asset.author() + " · " + asset.textureWidth() + "×" + asset.textureHeight(),
                            pw - 154), px + 8, cy + 23, Ui.DIM);
                    if (ui.button("visual:cosmetic:preview:" + asset.id(),
                            px + pw - 146, cy + 12, 64, 20, previewing ? "Viewing" : "Preview", previewing)) {
                        st.cosmeticPreviewId = asset.id();
                    }
                    if (equipped) {
                        ui.chip("Equipped", px + pw - 76, cy + 14, true);
                    } else if (ui.button("visual:cosmetic:equip:" + asset.id(),
                            px + pw - 76, cy + 12, 68, 20, "Equip", true)) {
                        if (CosmeticLoadoutManager.set(player.getUUID(), selectedSlot, asset.id())) {
                            st.toast("Equipped " + asset.name(), false);
                        } else st.toast("Could not save cosmetic loadout", true);
                    }
                    cy += 47;
                }
            }
        }
        if (!CosmeticAssetManager.errors().isEmpty()) {
            cy = ui.paragraph(CosmeticAssetManager.errors().size()
                    + " cosmetic file(s) were rejected. Check the client log for validation details.",
                    px + 2, cy + 2, pw - 4, Ui.DIM);
        }

        // Player cosmetic trail controls are independent from sky and entity cosmetics.
        cy += 7;
        cy = ui.section("Cosmetic Trail", px, cy, pw);
        var trailConfig = dev.nebula.client.config.NebulaConfig.get();
        ui.card(px, cy, pw, 48, 7, trailConfig.cosmeticTrailEnabled);
        ui.text("Player movement trail", px + 8, cy + 7, Ui.TEXT);
        ui.text("Local visual effect · no server required", px + 8, cy + 24, Ui.DIM);
        boolean trailBefore = trailConfig.cosmeticTrailEnabled;
        trailConfig.cosmeticTrailEnabled = ui.toggle("visual:trail:enabled",
                px + pw - 28, cy + 14, trailConfig.cosmeticTrailEnabled);
        if (trailBefore != trailConfig.cosmeticTrailEnabled) {
            dev.nebula.client.config.NebulaConfig.save();
            st.toast(trailConfig.cosmeticTrailEnabled ? "Cosmetic Trail enabled" : "Cosmetic Trail disabled", false);
        }
        cy += 54;
        ui.text("Trail shape", px + 3, cy, Ui.TEXT);
        cy += 16;
        String[] trailShapes = {"SPIRAL", "RING", "WINGS", "HEART", "CUSTOM"};
        int trailGap = 3;
        int trailButtonW = (pw - trailGap * 4) / 5;
        for (int i = 0; i < trailShapes.length; i++) {
            String shape = trailShapes[i];
            if (ui.button("visual:trail:shape:" + shape,
                    px + i * (trailButtonW + trailGap), cy, trailButtonW, 20,
                    shape.substring(0, 1) + shape.substring(1).toLowerCase(java.util.Locale.ROOT),
                    trailConfig.cosmeticTrailShape.equals(shape))) {
                trailConfig.cosmeticTrailShape = shape;
                dev.nebula.client.config.NebulaConfig.save();
            }
        }
        cy += 25;
        ui.text("Trail color mode", px + 3, cy, Ui.TEXT);
        cy += 16;
        String[] trailColorModes = {"CUSTOM", "RGB", "NEBULA", "RAINBOW"};
        int modeGap = 3;
        int modeW = (pw - modeGap * 3) / 4;
        for (int i = 0; i < trailColorModes.length; i++) {
            String mode = trailColorModes[i];
            if (ui.button("visual:trail:color-mode:" + mode,
                    px + i * (modeW + modeGap), cy, modeW, 20,
                    mode.substring(0, 1) + mode.substring(1).toLowerCase(java.util.Locale.ROOT),
                    trailConfig.cosmeticTrailColorMode.equals(mode))) {
                trailConfig.cosmeticTrailColorMode = mode;
                dev.nebula.client.config.NebulaConfig.save();
            }
        }
        cy += 25;
        if ("CUSTOM".equals(trailConfig.cosmeticTrailColorMode)) {
            ui.text("Custom trail color · HEX", px + 3, cy, Ui.TEXT);
            cy += 16;
            editColor(ui, "visual:trail:custom-color", "Color", px + 3, cy, Math.min(120, pw - 6),
                    trailConfig.cosmeticTrailColor, value -> trailConfig.cosmeticTrailColor = value);
            cy += 40;
        } else {
            String modeLabel = trailConfig.cosmeticTrailColorMode.equals("NEBULA")
                    ? "Nebula gradient · purple / blue / cyan / pink"
                    : trailConfig.cosmeticTrailColorMode.equals("RGB")
                    ? "RGB cycle · smooth animated color transition"
                    : "Rainbow · full-spectrum particle colors";
            cy = ui.paragraph(modeLabel, px + 3, cy, pw - 6, Ui.DIM);
        }
        if ("CUSTOM".equals(trailConfig.cosmeticTrailShape)) {
            ui.text("Custom points · x,y; x,y; ...", px + 3, cy, Ui.DIM);
            cy += 14;
            StringBuilder customTrail = ui.textBuffer("visual:trail:custom-points");
            if (customTrail.length() == 0) customTrail.append(trailConfig.cosmeticTrailCustom);
            ui.textField("visual:trail:custom-points", px + 2, cy, pw - 4, 20, "0,0; 0.5,0.5; -0.5,1");
            String customValue = customTrail.toString().trim();
            if (!customValue.equals(trailConfig.cosmeticTrailCustom) && customValue.length() <= 512) {
                trailConfig.cosmeticTrailCustom = customValue;
                dev.nebula.client.config.NebulaConfig.save();
            }
            cy += 24;
            cy = ui.paragraph("Each pair is a point in the trail shape. Values are limited to ±3; up to 24 points.",
                    px + 2, cy, pw - 4, Ui.DIM);
        } else {
            cy = ui.paragraph("Shape: " + trailConfig.cosmeticTrailShape.toLowerCase(java.util.Locale.ROOT)
                    + " · follows your movement locally.", px + 2, cy, pw - 4, Ui.DIM);
        }

        } else if (page == dev.nebula.client.ui.Page.CUSTOM_SKY) {
        // Custom Sky has its own status and an actual texture reload action.
        cy += 7;
        cy = ui.section("Custom Sky", px, cy, pw);
        var config = dev.nebula.client.config.NebulaConfig.get();
        ui.text("Custom Sky rendering", px + 3, cy + 2, Ui.TEXT);
        boolean customSkyBefore = config.customSkyEnabled;
        config.customSkyEnabled = ui.toggle("visual:sky:enabled",
                px + pw - 28, cy, config.customSkyEnabled);
        if (customSkyBefore != config.customSkyEnabled) {
            dev.nebula.client.config.NebulaConfig.save();
            st.toast(config.customSkyEnabled ? "Custom Sky enabled" : "Custom Sky disabled", false);
        }
        cy += 20;
        ui.card(px, cy, pw, 66, 7, CustomSkyAssets.isLoaded());
        ui.text("Selected PNG", px + 8, cy + 7, Ui.TEXT);
        ui.text(ui.fit(CustomSkyAssets.selectedName(), pw - 100), px + 8, cy + 23,
                CustomSkyAssets.isLoaded() ? Ui.OK : Ui.DIM);
        if (ui.button("visual:sky:random", px + pw - 88, cy + 12, 80, 19, "Random PNG", true)) {
            boolean loaded = CustomSkyAssets.selectRandom();
            st.toast(loaded ? "Selected " + CustomSkyAssets.selectedName() : "No PNG found in the sky folder",
                    !loaded);
        }
        if (ui.button("visual:sky:reload", px + pw - 88, cy + 38, 80, 19, "Reload", true)) {
            boolean loaded = CustomSkyAssets.reload();
            st.toast(loaded ? "Custom Sky reloaded" : "Could not load selected PNG", !loaded);
        }
        ui.text(CustomSkyAssets.isLoaded() ? CustomSkyAssets.frameCount() + " frame(s) loaded" : "No texture loaded",
                px + 8, cy + 45, CustomSkyAssets.isLoaded() ? Ui.OK : Ui.DIM);
        cy += 71;
        cy = ui.paragraph("Drop any .png file into: " + CustomSkyAssets.imagePath()
                + " · No fixed filename required. Random PNG picks one locally on this client.",
                px + 2, cy, pw - 4, Ui.DIM);
        cy = ui.paragraph("Optional animation: frame_0.png, frame_1.png, ... (up to 32 frames).",
                px + 2, cy, pw - 4, Ui.DIM);
        ui.text("Falling Stars", px + 3, cy + 2, Ui.TEXT);
        boolean fallingStarsBefore = config.fallingStarsEnabled;
        config.fallingStarsEnabled = ui.toggle("visual:sky:falling-stars", px + pw - 28, cy, config.fallingStarsEnabled);
        if (fallingStarsBefore != config.fallingStarsEnabled) {
            dev.nebula.client.config.NebulaConfig.save();
            st.toast(config.fallingStarsEnabled ? "Falling Stars enabled" : "Falling Stars disabled", false);
        }
        cy += 19;
        ui.text(config.fallingStarsEnabled ? "ON · glowing comets fade as they fall" : "OFF · comet overlay disabled",
                px + 3, cy, config.fallingStarsEnabled ? Ui.OK : Ui.DIM);
        cy += 17;
        if (config.fallingStarsEnabled) {
            int oldSpeed = config.fallingStarsSpeed, oldSize = config.fallingStarsSize;
            int oldDensity = config.fallingStarsDensity, oldLifetime = config.fallingStarsLifetime;
            ui.text("Comet speed", px + 4, cy, Ui.TEXT);
            ui.textRight(String.valueOf(config.fallingStarsSpeed), px + pw - 4, cy, Ui.DIM);
            config.fallingStarsSpeed = ui.slider("visual:sky:stars-speed", px + 4, cy + 13, pw - 8, config.fallingStarsSpeed, 1, 5);
            cy += 32;
            ui.text("Comet size", px + 4, cy, Ui.TEXT);
            ui.textRight(String.valueOf(config.fallingStarsSize), px + pw - 4, cy, Ui.DIM);
            config.fallingStarsSize = ui.slider("visual:sky:stars-size", px + 4, cy + 13, pw - 8, config.fallingStarsSize, 1, 5);
            cy += 32;
            ui.text("Comet density", px + 4, cy, Ui.TEXT);
            ui.textRight(String.valueOf(config.fallingStarsDensity), px + pw - 4, cy, Ui.DIM);
            config.fallingStarsDensity = ui.slider("visual:sky:stars-density", px + 4, cy + 13, pw - 8, config.fallingStarsDensity, 1, 5);
            cy += 32;
            ui.text("Comet lifetime", px + 4, cy, Ui.TEXT);
            ui.textRight(String.valueOf(config.fallingStarsLifetime), px + pw - 4, cy, Ui.DIM);
            config.fallingStarsLifetime = ui.slider("visual:sky:stars-lifetime", px + 4, cy + 13, pw - 8, config.fallingStarsLifetime, 1, 5);
            cy += 34;
            if (oldSpeed != config.fallingStarsSpeed || oldSize != config.fallingStarsSize
                    || oldDensity != config.fallingStarsDensity || oldLifetime != config.fallingStarsLifetime) {
                dev.nebula.client.config.NebulaConfig.save();
            }
        }
        ui.text("Sky style", px + 3, cy, Ui.TEXT);
        cy += 16;
        String[] skyStyles = {"IMAGE", "GRADIENT", "NEBULA"};
        int styleW = (pw - 6) / 3;
        for (int i = 0; i < skyStyles.length; i++) {
            String style = skyStyles[i];
            if (ui.button("visual:sky:style:" + style, px + i * (styleW + 3), cy, styleW, 20,
                    style.substring(0, 1) + style.substring(1).toLowerCase(java.util.Locale.ROOT),
                    config.customSkyStyle.equals(style))) {
                config.customSkyStyle = style;
                dev.nebula.client.config.NebulaConfig.save();
            }
        }
        cy += 25;
        cy = ui.paragraph(config.customSkyStyle.equals("IMAGE")
                ? "Image · your PNG, tinted by the gradient colors below (white = no tint)."
                : config.customSkyStyle.equals("GRADIENT")
                ? "Gradient · smooth blend from the Bottom color (horizon) to the Top color (zenith)."
                : "Nebula · built-in violet gradient. Top/Bottom colors are ignored.",
                px + 2, cy, pw - 4, Ui.DIM);
        ui.text("Gradient colors · HEX", px + 3, cy, Ui.TEXT);
        cy += 15;
        editColor(ui, "visual:sky:gradient-top", "Top", px + 3, cy, colorW,
                config.customSkyGradientTop, value -> config.customSkyGradientTop = value);
        editColor(ui, "visual:sky:gradient-bottom", "Bottom", px + 9 + colorW, cy, colorW,
                config.customSkyGradientBottom, value -> config.customSkyGradientBottom = value);
        cy += 40;

        } else if (page == dev.nebula.client.ui.Page.CYBERSPACE) {
        // Cyberspace replaces the sky with a digital horizon and adds a circuit-grid floor.
        cy += 7;
        cy = ui.section("Cyberspace", px, cy, pw);
        ui.card(px, cy, pw, 58, 7, dev.nebula.client.config.NebulaConfig.get().cyberspaceEnabled);
        ui.text("Digital dimension", px + 8, cy + 7, Ui.TEXT);
        ui.text("Neon grid floor · circuit traces · purple horizon", px + 8, cy + 24, Ui.DIM);
        var cyberspaceConfig = dev.nebula.client.config.NebulaConfig.get();
        boolean cyberspaceBefore = cyberspaceConfig.cyberspaceEnabled;
        cyberspaceConfig.cyberspaceEnabled = ui.toggle("visual:cyberspace:enabled",
                px + pw - 28, cy + 17, cyberspaceConfig.cyberspaceEnabled);
        if (cyberspaceBefore != cyberspaceConfig.cyberspaceEnabled) {
            dev.nebula.client.config.NebulaConfig.save();
            st.toast(cyberspaceConfig.cyberspaceEnabled ? "Cyberspace enabled" : "Cyberspace disabled", false);
        }
        cy += 63;
        cy = ui.paragraph("Toggle replaces the custom sky while enabled. Disable it to return to your Custom Sky PNG.",
                px + 2, cy, pw - 4, Ui.DIM);
        ui.text("Gradient colors · HEX", px + 3, cy, Ui.TEXT);
        cy += 15;
        editColor(ui, "visual:cyberspace:gradient-top", "Top", px + 3, cy, colorW,
                cyberspaceConfig.cyberspaceGradientTop, value -> cyberspaceConfig.cyberspaceGradientTop = value);
        editColor(ui, "visual:cyberspace:gradient-bottom", "Bottom", px + 9 + colorW, cy, colorW,
                cyberspaceConfig.cyberspaceGradientBottom, value -> cyberspaceConfig.cyberspaceGradientBottom = value);
        cy += 40;

        } else if (page == dev.nebula.client.ui.Page.SHOCKWAVE) {
        // Shockwave tuning. Values are stored with the Nebula profile.
        cy += 7;
        cy = ui.section("Shockwave", px, cy, pw);
        var shockwaveConfig = dev.nebula.client.config.NebulaConfig.get();
        ui.card(px, cy, pw, 48, 7, shockwaveConfig.shockwaveEnabled);
        ui.text("Landing impact effect", px + 8, cy + 7, Ui.TEXT);
        ui.text("Tune the fracture wave and block lift.", px + 8, cy + 24, Ui.DIM);
        boolean shockwaveBefore = shockwaveConfig.shockwaveEnabled;
        shockwaveConfig.shockwaveEnabled = ui.toggle("visual:shockwave:enabled",
                px + pw - 28, cy + 14, shockwaveConfig.shockwaveEnabled);
        if (shockwaveBefore != shockwaveConfig.shockwaveEnabled) {
            dev.nebula.client.config.NebulaConfig.save();
            st.toast(shockwaveConfig.shockwaveEnabled ? "Shockwave enabled" : "Shockwave disabled", false);
        }
        cy += 53;
        int oldShockwaveRadius = shockwaveConfig.shockwaveRadius;
        int oldShockwaveLift = shockwaveConfig.shockwaveLiftHeight;
        int oldShockwaveSpeed = shockwaveConfig.shockwaveSpeed;
        int oldShockwaveLimit = shockwaveConfig.shockwaveBlockLimit;
        int oldIntensity = shockwaveConfig.shockwaveIntensity;
        int oldDebrisAmount = shockwaveConfig.shockwaveDebrisAmount;
        int oldDebrisSize = shockwaveConfig.shockwaveDebrisSize;
        int oldDebrisForce = shockwaveConfig.shockwaveDebrisForce;
        boolean oldSound = shockwaveConfig.shockwaveSound;
        boolean oldFractures = shockwaveConfig.shockwaveFractures;
        boolean oldBlockLift = shockwaveConfig.shockwaveBlockLift;
        boolean oldDebris = shockwaveConfig.shockwaveDebris;
        boolean oldImpact = shockwaveConfig.shockwaveImpact;
        ui.text("Wave Radius", px + 4, cy, Ui.TEXT);
        ui.textRight(shockwaveConfig.shockwaveRadius + " blocks", px + pw - 4, cy, Ui.DIM);
        shockwaveConfig.shockwaveRadius = ui.slider("visual:shockwave:radius", px + 4, cy + 13, pw - 8,
                shockwaveConfig.shockwaveRadius, 1, 5);
        cy += 32;
        ui.text("Maximum Lift Height", px + 4, cy, Ui.TEXT);
        ui.textRight(shockwaveConfig.shockwaveLiftHeight + " blocks", px + pw - 4, cy, Ui.DIM);
        shockwaveConfig.shockwaveLiftHeight = ui.slider("visual:shockwave:lift", px + 4, cy + 13, pw - 8,
                shockwaveConfig.shockwaveLiftHeight, 1, 4);
        cy += 32;
        ui.text("Wave Speed", px + 4, cy, Ui.TEXT);
        ui.textRight(shockwaveConfig.shockwaveSpeed + (shockwaveConfig.shockwaveSpeed == 1 ? " tick" : " ticks"),
                px + pw - 4, cy, Ui.DIM);
        shockwaveConfig.shockwaveSpeed = ui.slider("visual:shockwave:speed", px + 4, cy + 13, pw - 8,
                shockwaveConfig.shockwaveSpeed, 1, 5);
        cy += 32;
        ui.text("Maximum Lifted Blocks", px + 4, cy, Ui.TEXT);
        ui.textRight(String.valueOf(shockwaveConfig.shockwaveBlockLimit), px + pw - 4, cy, Ui.DIM);
        shockwaveConfig.shockwaveBlockLimit = ui.slider("visual:shockwave:block-limit", px + 4, cy + 13, pw - 8,
                shockwaveConfig.shockwaveBlockLimit, 10, 100);
        cy += 32;
        if (oldShockwaveRadius != shockwaveConfig.shockwaveRadius
                || oldShockwaveLift != shockwaveConfig.shockwaveLiftHeight
                || oldShockwaveSpeed != shockwaveConfig.shockwaveSpeed
                || oldShockwaveLimit != shockwaveConfig.shockwaveBlockLimit) {
            dev.nebula.client.config.NebulaConfig.save();
        }
        cy = ui.section("Fracture Intensity & Debris", px, cy + 5, pw);
        ui.text("Fracture Intensity", px + 4, cy, Ui.TEXT);
        shockwaveConfig.shockwaveIntensity = ui.slider("visual:shockwave:intensity", px + 4, cy + 13, pw - 8, shockwaveConfig.shockwaveIntensity, 1, 5);
        cy += 34;
        ui.text("Debris Amount", px + 4, cy, Ui.TEXT);
        shockwaveConfig.shockwaveDebrisAmount = ui.slider("visual:shockwave:debris-amount", px + 4, cy + 13, pw - 8, shockwaveConfig.shockwaveDebrisAmount, 0, 50);
        cy += 34;
        ui.text("Debris Size", px + 4, cy, Ui.TEXT);
        shockwaveConfig.shockwaveDebrisSize = ui.slider("visual:shockwave:debris-size", px + 4, cy + 13, pw - 8, shockwaveConfig.shockwaveDebrisSize, 1, 5);
        cy += 34;
        ui.text("Debris Launch Force", px + 4, cy, Ui.TEXT);
        shockwaveConfig.shockwaveDebrisForce = ui.slider("visual:shockwave:debris-force", px + 4, cy + 13, pw - 8, shockwaveConfig.shockwaveDebrisForce, 1, 5);
        cy += 34;
        cy = ui.section("Shockwave Appearance", px, cy + 5, pw);
        String[] shockwaveModes = {"CUSTOM", "RGB", "NEBULA", "RAINBOW"};
        int shockModeW = (pw - 9) / 4;
        for (int i = 0; i < shockwaveModes.length; i++) {
            String mode = shockwaveModes[i];
            if (ui.button("visual:shockwave:color-mode:" + mode, px + i * (shockModeW + 3), cy, shockModeW, 20, mode.substring(0, 1) + mode.substring(1).toLowerCase(java.util.Locale.ROOT), shockwaveConfig.shockwaveColorMode.equals(mode))) {
                shockwaveConfig.shockwaveColorMode = mode;
                dev.nebula.client.config.NebulaConfig.save();
            }
        }
        cy += 25;
        cy = ui.section("Live Shockwave Preview", px, cy, pw);
        renderShockwavePreview(ui, px, cy, pw, 88, shockwaveConfig);
        cy += 94;
        if ("CUSTOM".equals(shockwaveConfig.shockwaveColorMode)) {
            editColor(ui, "visual:shockwave:custom-color", "Fracture Color HEX", px + 3, cy, Math.min(120, pw - 6), shockwaveConfig.shockwaveFractureColor, value -> shockwaveConfig.shockwaveFractureColor = value);
            cy += 40;
        } else {
            cy = ui.paragraph("RGB / Rainbow cycle colors; Nebula blends purple, blue, cyan and pink.", px + 2, cy, pw - 4, Ui.DIM);
        }
        cy = ui.section("Effect Controls", px, cy + 5, pw);
        ui.text("Impact Sound", px + 4, cy + 2, Ui.TEXT);
        shockwaveConfig.shockwaveSound = ui.toggle("visual:shockwave:sound", px + pw - 28, cy, shockwaveConfig.shockwaveSound);
        cy += 21;
        ui.text("Ground Fractures", px + 4, cy + 2, Ui.TEXT);
        shockwaveConfig.shockwaveFractures = ui.toggle("visual:shockwave:fractures", px + pw - 28, cy, shockwaveConfig.shockwaveFractures);
        cy += 21;
        ui.text("Block Lift", px + 4, cy + 2, Ui.TEXT);
        shockwaveConfig.shockwaveBlockLift = ui.toggle("visual:shockwave:block-lift", px + pw - 28, cy, shockwaveConfig.shockwaveBlockLift);
        cy += 21;
        ui.text("Particle Debris", px + 4, cy + 2, Ui.TEXT);
        shockwaveConfig.shockwaveDebris = ui.toggle("visual:shockwave:debris", px + pw - 28, cy, shockwaveConfig.shockwaveDebris);
        cy += 21;
        ui.text("Landing Impact", px + 4, cy + 2, Ui.TEXT);
        shockwaveConfig.shockwaveImpact = ui.toggle("visual:shockwave:impact", px + pw - 28, cy, shockwaveConfig.shockwaveImpact);
        cy += 22;
        if (oldShockwaveRadius != shockwaveConfig.shockwaveRadius
                || oldShockwaveLift != shockwaveConfig.shockwaveLiftHeight
                || oldShockwaveSpeed != shockwaveConfig.shockwaveSpeed
                || oldShockwaveLimit != shockwaveConfig.shockwaveBlockLimit
                || oldIntensity != shockwaveConfig.shockwaveIntensity
                || oldDebrisAmount != shockwaveConfig.shockwaveDebrisAmount
                || oldDebrisSize != shockwaveConfig.shockwaveDebrisSize
                || oldDebrisForce != shockwaveConfig.shockwaveDebrisForce
                || oldSound != shockwaveConfig.shockwaveSound
                || oldFractures != shockwaveConfig.shockwaveFractures
                || oldBlockLift != shockwaveConfig.shockwaveBlockLift
                || oldDebris != shockwaveConfig.shockwaveDebris
                || oldImpact != shockwaveConfig.shockwaveImpact) {
            dev.nebula.client.config.NebulaConfig.save();
        }

        }
        ui.endScroll(id, x, y, w, h, cy + 4);

    }


    /**
     * Renders the actual player model through Minecraft's inventory entity renderer.
     * A scoped render override attaches the selected asset without changing saved loadout.
     */
    private static void renderCosmeticGeometryPreview(Ui ui, UiState state,
                                                       net.minecraft.world.entity.player.Player player,
                                                       CosmeticLoadoutManager.Slot slot,
                                                       int x, int y, int width, int height,
                                                       CosmeticAssetManager.CosmeticAsset asset) {
        Draw.round(ui.g, x, y, width, height, 8, 0xD90C1024);
        Draw.outline(ui.g, x, y, width, height, 8, 0x665C4B91);
        Draw.stars(ui.g, x + 3, y + 3, width - 6, height - 6, ui.now, 18, 0x8B65FF);

        String dragId = "visual:cosmetic:model-drag";
        boolean overPreview = ui.hover(x + 4, y + 4, width - 8, height - 8);
        if (ui.hasUnconsumedClick() && overPreview) {
            ui.consumeClick();
            ui.activeId = dragId;
            state.cosmeticPreviewDragging = true;
            state.cosmeticPreviewLastMouseX = (float) ui.mx;
        }
        if (!ui.mouseDown) {
            state.cosmeticPreviewDragging = false;
            if (dragId.equals(ui.activeId)) ui.activeId = null;
        }
        if (state.cosmeticPreviewDragging && ui.mouseDown && dragId.equals(ui.activeId)) {
            state.cosmeticPreviewRotation += (float) (ui.mx - state.cosmeticPreviewLastMouseX) * 1.35f;
            state.cosmeticPreviewLastMouseX = (float) ui.mx;
        }
        if (overPreview) {
            double wheel = ui.takeWheel(x + 4, y + 4, width - 8, height - 8);
            if (wheel != 0) state.cosmeticPreviewZoom = Math.max(34,
                    Math.min(88, state.cosmeticPreviewZoom + (wheel > 0 ? 4 : -4)));
        }

        ui.text("DRAG TO ROTATE", x + 8, y + 7, Ui.DIM);
        ui.textRight("ZOOM " + state.cosmeticPreviewZoom + "%", x + width - 8, y + 7, Ui.DIM);
        int boxWidth = Math.min(width - 18, 112);
        int left = x + (width - boxWidth) / 2;
        int bottom = y + height - 7;
        float mouseYaw = (float) Math.sin(Math.toRadians(state.cosmeticPreviewRotation)) * 42.0f;
        float mousePitch = (float) Math.cos(Math.toRadians(state.cosmeticPreviewRotation)) * 12.0f;
        CosmeticRenderLayer.beginPreview(player.getUUID(), slot, asset.id());
        try {
            InventoryScreen.renderEntityInInventoryFollowsMouse(ui.g,
                    left, y + 12, left + boxWidth, bottom,
                    Math.round(48.0f * state.cosmeticPreviewZoom / 100.0f),
                    0.0625f, mouseYaw, mousePitch, player);
        } finally {
            CosmeticRenderLayer.endPreview();
        }
        ui.textCentered(asset.name(), x + width / 2, y + height - 14, Ui.TEXT);
    }

    private static void renderShockwavePreview(Ui ui, int x, int y, int width, int height,
                                               dev.nebula.client.config.NebulaConfig config) {
        Draw.round(ui.g, x, y, width, height, 8, 0xD90C1024);
        Draw.outline(ui.g, x, y, width, height, 8, 0x665C4B91);
        int cx = x + width / 2;
        int cy = y + height / 2 + 2;
        double phase = (ui.now % 1800L) / 1800.0D * Math.PI * 2.0D;
        int maxRadius = Math.max(18, Math.min(width / 2 - 18, 38));
        float pulse = (float) (0.5D + 0.5D * Math.sin(phase));
        int primary;
        int secondary;
        String mode = config.shockwaveColorMode == null ? "NEBULA" : config.shockwaveColorMode;
        if ("CUSTOM".equals(mode)) {
            primary = config.shockwaveFractureColor & 0xFFFFFF;
            secondary = (Draw.lerp(0xFFFFFFFF, 0xFF000000 | primary, 0.35F)) & 0xFFFFFF;
        } else if ("RGB".equals(mode) || "RAINBOW".equals(mode)) {
            float hue = (ui.now % ("RGB".equals(mode) ? 5000L : 2600L))
                    / (float) ("RGB".equals(mode) ? 5000L : 2600L);
            primary = net.minecraft.util.Mth.hsvToRgb(hue, 0.82F, 1.0F) & 0xFFFFFF;
            secondary = net.minecraft.util.Mth.hsvToRgb((hue + 0.16F) % 1.0F, 0.9F, 1.0F) & 0xFFFFFF;
        } else {
            int step = (int) ((ui.now / 450L) % 4L);
            int[] colors = {0xF53DFF, 0x713DFF, 0x27C8FF, 0xFF4FA3};
            primary = colors[step];
            secondary = colors[(step + 1) % colors.length];
        }
        Draw.radial(ui.g, cx, cy, maxRadius + 8, primary, 0.28F + pulse * 0.16F);
        Draw.circle(ui.g, cx, cy, 4 + config.shockwaveIntensity, Draw.argb(primary, 0.9F));
        int rings = Math.max(1, Math.min(3, config.shockwaveIntensity));
        for (int i = 0; i < rings; i++) {
            int radius = Math.max(8, (int) (maxRadius * (0.42F + i * 0.22F) + pulse * 3.0F));
            Draw.ring(ui.g, cx, cy, radius, Draw.argb(i % 2 == 0 ? primary : secondary, 0.9F - i * 0.16F));
        }
        if (config.shockwaveFractures) {
            int arms = 6 + config.shockwaveIntensity * 2;
            for (int i = 0; i < arms; i++) {
                double angle = Math.PI * 2.0D * i / arms;
                double length = maxRadius * (0.62D + (i % 3) * 0.11D);
                float lastX = cx, lastY = cy;
                for (int segment = 1; segment <= config.shockwaveIntensity + 1; segment++) {
                    double distance = length * segment / (config.shockwaveIntensity + 1.0D);
                    double jitter = Math.sin(i * 4.7D + segment * 2.2D) * 2.4D;
                    float nextX = (float) (cx + Math.cos(angle) * distance + Math.cos(angle + Math.PI / 2.0D) * jitter);
                    float nextY = (float) (cy + Math.sin(angle) * distance + Math.sin(angle + Math.PI / 2.0D) * jitter);
                    Draw.line(ui.g, lastX, lastY, nextX, nextY,
                            Draw.argb(segment % 2 == 0 ? secondary : primary, 0.82F));
                    lastX = nextX;
                    lastY = nextY;
                }
            }
        }
        if (config.shockwaveDebris && config.shockwaveDebrisAmount > 0) {
            int dots = Math.min(12, config.shockwaveDebrisAmount / 4);
            for (int i = 0; i < dots; i++) {
                double angle = i * 2.399963229728653D;
                double distance = maxRadius * (0.45D + ((i * 37) % 50) / 100.0D);
                int dx = (int) Math.round(Math.cos(angle) * distance);
                int dy = (int) Math.round(Math.sin(angle) * distance * 0.58D);
                Draw.circle(ui.g, cx + dx, cy + dy, Math.max(1, config.shockwaveDebrisSize / 2),
                        Draw.argb(secondary, 0.75F));
            }
        }
        ui.text("LIVE CONFIG PREVIEW", x + 8, y + 6, Ui.DIM);
    }

    /**
     * Per-item placement sliders. They edit the same {@link CosmeticTransformStore} entry the render
     * layer reads, so the preview above and the equipped cosmetic in the world always match.
     */
    private static int placementControls(Ui ui, UiState st, int px, int cy, int pw,
                                         CosmeticAssetManager.CosmeticAsset asset) {
        CosmeticTransform t = CosmeticTransformStore.get(asset);
        cy = ui.section("Placement · this item only", px, cy, pw);
        int[] before = {
                pct(t.uniform()), pct(t.scaleX()), pct(t.scaleY()), pct(t.scaleZ()),
                half(t.posX()), half(t.posY()), half(t.posZ()),
                Math.round(t.rotX()), Math.round(t.rotY()), Math.round(t.rotZ())};
        int[] v = before.clone();
        String id = "visual:cosmetic:place:";
        v[0] = placementSlider(ui, id + "uniform", "Uniform scale", v[0] + "%", px, cy, pw, v[0], 5, 400); cy += 32;
        v[1] = placementSlider(ui, id + "sx", "Scale X", v[1] + "%", px, cy, pw, v[1], 5, 400); cy += 32;
        v[2] = placementSlider(ui, id + "sy", "Scale Y", v[2] + "%", px, cy, pw, v[2], 5, 400); cy += 32;
        v[3] = placementSlider(ui, id + "sz", "Scale Z", v[3] + "%", px, cy, pw, v[3], 5, 400); cy += 32;
        v[4] = placementSlider(ui, id + "px", "Position X", (v[4] / 2.0f) + " px", px, cy, pw, v[4], -64, 64); cy += 32;
        v[5] = placementSlider(ui, id + "py", "Position Y (up)", (v[5] / 2.0f) + " px", px, cy, pw, v[5], -64, 64); cy += 32;
        v[6] = placementSlider(ui, id + "pz", "Position Z", (v[6] / 2.0f) + " px", px, cy, pw, v[6], -64, 64); cy += 32;
        v[7] = placementSlider(ui, id + "rx", "Rotation X", v[7] + "°", px, cy, pw, v[7], -180, 180); cy += 32;
        v[8] = placementSlider(ui, id + "ry", "Rotation Y", v[8] + "°", px, cy, pw, v[8], -180, 180); cy += 32;
        v[9] = placementSlider(ui, id + "rz", "Rotation Z", v[9] + "°", px, cy, pw, v[9], -180, 180); cy += 34;
        if (!java.util.Arrays.equals(before, v)) {
            CosmeticTransformStore.set(asset.id(), new CosmeticTransform(
                    v[4] / 2.0f, v[5] / 2.0f, v[6] / 2.0f, v[7], v[8], v[9],
                    v[1] / 100.0f, v[2] / 100.0f, v[3] / 100.0f, v[0] / 100.0f));
        }
        if (ui.button("visual:cosmetic:reset-placement", px, cy, pw, 20,
                "Reset to original size & position", false)) {
            CosmeticTransformStore.reset(asset.id());
            st.toast("Placement reset", false);
        }
        return cy + 28;
    }

    private static int placementSlider(Ui ui, String id, String label, String value, int px, int cy, int pw,
                                       int current, int min, int max) {
        ui.text(label, px + 4, cy, Ui.TEXT);
        ui.textRight(value, px + pw - 4, cy, Ui.DIM);
        return ui.slider(id, px + 4, cy + 13, pw - 8, Math.max(min, Math.min(max, current)), min, max);
    }

    private static int pct(float scale) { return Math.round(scale * 100.0f); }
    private static int half(float pixels) { return Math.round(pixels * 2.0f); }

    private static void editColor(Ui ui, String id, String label, int x, int y, int width,
                                  int current, java.util.function.IntConsumer setter) {
        ui.text(label, x, y, Ui.DIM);
        StringBuilder value = ui.textBuffer(id);
        if (value.length() == 0) value.append(String.format(java.util.Locale.ROOT, "%06X", current & 0xFFFFFF));
        ui.textField(id, x, y + 12, width, 19, "RRGGBB");
        String hex = value.toString().trim().replace("#", "");
        if (hex.length() == 6) {
            try {
                int parsed = Integer.parseInt(hex, 16) & 0xFFFFFF;
                if (parsed != current) {
                    setter.accept(parsed);
                    dev.nebula.client.config.NebulaConfig.save();
                }
            } catch (NumberFormatException ignored) {
                // Keep the last valid color until the user enters six hexadecimal digits.
            }
        }
    }
}
