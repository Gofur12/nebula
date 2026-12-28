package dev.nebula.client.ui.pages;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.ui.Page;
import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;

/** Soundify integration controls. Gameplay replacement remains pending. */
public final class SoundifyPage {
    private SoundifyPage() {}

    public static void render(Ui ui, UiState st, int x, int y, int w, int h) {
        String id = "scroll:soundify";
        int cy = ui.beginScroll(id, x, y, w, h) + 2;
        int px = x + 4, pw = w - 14;
        ui.card(px, cy, pw, 52, 10, true);
        ui.text("SOUNDIFY HUB", px + 10, cy + 9, Ui.TEXT);
        ui.text("Nebula audio integration", px + 10, cy + 25, Ui.DIM);
        ui.text("UI + local feedback controls", px + 10, cy + 39, Ui.DIM);
        cy += 60;
        cy = ui.section("Nebula UI audio", px, cy, pw);
        NebulaConfig cfg = ui.cfg;
        ui.card(px, cy, pw, 28, 7, false);
        ui.text("Enable UI audio tuning", px + 8, cy + 9, Ui.TEXT);
        boolean enabled = ui.toggle("soundify:ui-enabled", px + pw - 29, cy + 6, cfg.soundifyUiEnabled);
        if (enabled != cfg.soundifyUiEnabled) {
            cfg.soundifyUiEnabled = enabled;
            if (cfg.autoSave) NebulaConfig.save();
        }
        cy += 34;
        ui.card(px, cy, pw, 44, 7, false);
        ui.text("UI volume: " + cfg.soundifyUiVolume + "%", px + 8, cy + 6, Ui.TEXT);
        int volume = ui.slider("soundify:ui-volume", px + 8, cy + 20, pw - 16, cfg.soundifyUiVolume, 0, 100);
        if (volume != cfg.soundifyUiVolume) {
            cfg.soundifyUiVolume = volume;
            if (cfg.autoSave) NebulaConfig.save();
        }
        cy += 50;
        ui.card(px, cy, pw, 44, 7, false);
        ui.text("UI pitch: " + cfg.soundifyUiPitch + "%", px + 8, cy + 6, Ui.TEXT);
        int pitch = ui.slider("soundify:ui-pitch", px + 8, cy + 20, pw - 16, cfg.soundifyUiPitch, 50, 200);
        if (pitch != cfg.soundifyUiPitch) {
            cfg.soundifyUiPitch = pitch;
            if (cfg.autoSave) NebulaConfig.save();
        }
        cy += 50;
        if (ui.button("soundify:preview-ui", px, cy, pw, 22, "Preview UI click", false)) {
            dev.nebula.client.sound.NebulaSounds.play(dev.nebula.client.sound.NebulaSounds.Kind.CLICK, "nebula_purple");
        }
        cy += 28;
        cy = ui.paragraph("These sliders affect Nebula interface sounds. Experimental gameplay feedback is configured separately.", px + 2, cy, pw - 4, Ui.DIM) + 6;
        if (ui.button("soundify:reset-ui", px, cy, pw, 22, "Reset UI audio", false)) {
            cfg.soundifyUiEnabled = true;
            cfg.soundifyUiVolume = 100;
            cfg.soundifyUiPitch = 100;
            if (cfg.autoSave) NebulaConfig.save();
        }
        cy += 28;
        cy = ui.section("UI audio presets", px, cy, pw);
        if (ui.button("soundify:preset-soft", px, cy, pw, 22, "Soft UI", false)) {
            cfg.soundifyUiEnabled = true;
            cfg.soundifyUiVolume = 45;
            cfg.soundifyUiPitch = 90;
            if (cfg.autoSave) NebulaConfig.save();
        }
        cy += 28;
        if (ui.button("soundify:preset-crisp", px, cy, pw, 22, "Crisp UI", false)) {
            cfg.soundifyUiEnabled = true;
            cfg.soundifyUiVolume = 85;
            cfg.soundifyUiPitch = 115;
            if (cfg.autoSave) NebulaConfig.save();
        }
        cy += 28;
        cy = ui.section("Gameplay feedback (experimental)", px, cy, pw);
        ui.card(px, cy, pw, 28, 7, false);
        ui.text("Local attack feedback", px + 8, cy + 9, Ui.TEXT);
        boolean attackFeedback = ui.toggle("soundify:attack-feedback", px + pw - 29, cy + 6, cfg.soundifyAttackFeedback);
        if (attackFeedback != cfg.soundifyAttackFeedback) {
            cfg.soundifyAttackFeedback = attackFeedback;
            if (cfg.autoSave) NebulaConfig.save();
        }
        cy += 34;
        cy = ui.paragraph("Adds a Nebula UI click on attack attempts. Does not replace vanilla sounds or use Soundify assets.", px + 2, cy, pw - 4, Ui.DIM) + 6;
        cy = ui.section("Inventory feedback (experimental)", px, cy, pw);
        ui.card(px, cy, pw, 28, 7, false);
        ui.text("Local inventory clicks", px + 8, cy + 9, Ui.TEXT);
        boolean inventoryFeedback = ui.toggle("soundify:inventory-feedback", px + pw - 29, cy + 6, cfg.soundifyInventoryFeedback);
        if (inventoryFeedback != cfg.soundifyInventoryFeedback) {
            cfg.soundifyInventoryFeedback = inventoryFeedback;
            if (cfg.autoSave) NebulaConfig.save();
        }
        cy += 34;
        cy = ui.paragraph("Adds local click feedback using Nebula sounds. Does not replace vanilla audio.", px + 2, cy, pw - 4, Ui.DIM) + 6;
        cy = ui.section("Inventory audio preview", px, cy, pw);
        if (ui.button("soundify:preview-inventory-click", px, cy, pw, 22, "Preview slot click", false)) {
            dev.nebula.client.sound.NebulaSounds.play(dev.nebula.client.sound.NebulaSounds.Kind.CLICK, "nebula_purple");
        }
        cy += 28;
        if (ui.button("soundify:preview-inventory-switch", px, cy, pw, 22, "Preview slot switch", false)) {
            dev.nebula.client.sound.NebulaSounds.play(dev.nebula.client.sound.NebulaSounds.Kind.SWITCH, "nebula_purple");
        }
        cy += 28;
        cy = ui.paragraph("Preview uses Nebula UI sounds. Inventory feedback is experimental; original Soundify assets are not connected.", px + 2, cy, pw - 4, Ui.DIM) + 6;
        cy = ui.section("Hotbar feedback (experimental)", px, cy, pw);
        ui.card(px, cy, pw, 28, 7, false);
        ui.text("Local hotbar switch", px + 8, cy + 9, Ui.TEXT);
        boolean hotbarFeedback = ui.toggle("soundify:hotbar-feedback", px + pw - 29, cy + 6, cfg.soundifyHotbarFeedback);
        if (hotbarFeedback != cfg.soundifyHotbarFeedback) {
            cfg.soundifyHotbarFeedback = hotbarFeedback;
            if (cfg.autoSave) NebulaConfig.save();
        }
        cy += 34;
        cy = ui.paragraph("Adds a local sound when the selected hotbar slot changes in-game. Vanilla audio remains unchanged.", px + 2, cy, pw - 4, Ui.DIM) + 6;
        cy = ui.section("Inventory drop feedback (experimental)", px, cy, pw);
        ui.card(px, cy, pw, 28, 7, false);
        ui.text("Inventory throw sound", px + 8, cy + 9, Ui.TEXT);
        boolean dropFeedback = ui.toggle("soundify:drop-feedback", px + pw - 29, cy + 6, cfg.soundifyDropFeedback);
        if (dropFeedback != cfg.soundifyDropFeedback) {
            cfg.soundifyDropFeedback = dropFeedback;
            if (cfg.autoSave) NebulaConfig.save();
        }
        cy += 34;
        cy = ui.paragraph("Adds a tick for inventory throw actions. Keyboard drops and world pickups are not covered.", px + 2, cy, pw - 4, Ui.DIM) + 6;
        if (ui.button("soundify:preview-drop", px, cy, pw, 22, "Preview inventory throw", false)) {
            dev.nebula.client.sound.NebulaSounds.play(dev.nebula.client.sound.NebulaSounds.Kind.TICK, "nebula_purple");
        }
        cy += 28;
        cy = ui.section("Armor feedback (experimental)", px, cy, pw);
        ui.card(px, cy, pw, 28, 7, false);
        ui.text("Local armor changes", px + 8, cy + 9, Ui.TEXT);
        boolean armorFeedback = ui.toggle("soundify:armor-feedback", px + pw - 29, cy + 6, cfg.soundifyArmorFeedback);
        if (armorFeedback != cfg.soundifyArmorFeedback) {
            cfg.soundifyArmorFeedback = armorFeedback;
            if (cfg.autoSave) NebulaConfig.save();
        }
        cy += 34;
        cy = ui.paragraph("Adds a local tick when equipped armor changes. Vanilla audio remains unchanged.", px + 2, cy, pw - 4, Ui.DIM) + 6;
        if (ui.button("soundify:preview-armor", px, cy, pw, 22, "Preview armor feedback", false)) {
            dev.nebula.client.sound.NebulaSounds.play(dev.nebula.client.sound.NebulaSounds.Kind.TICK, "nebula_purple");
        }
        cy += 28;
        cy = ui.section("Inventory gain (experimental)", px, cy, pw);
        ui.card(px, cy, pw, 28, 7, false);
        ui.text("Local inventory gain", px + 8, cy + 9, Ui.TEXT);
        boolean gainFeedback = ui.toggle("soundify:gain-feedback", px + pw - 29, cy + 6, cfg.soundifyInventoryGainFeedback);
        if (gainFeedback != cfg.soundifyInventoryGainFeedback) {
            cfg.soundifyInventoryGainFeedback = gainFeedback;
            if (cfg.autoSave) NebulaConfig.save();
        }
        cy += 34;
        cy = ui.paragraph("Ticks when total inventory item count increases in-game. Includes pickups and other gains; not a pickup-only detector.", px + 2, cy, pw - 4, Ui.DIM) + 6;
        if (ui.button("soundify:preview-gain", px, cy, pw, 22, "Preview inventory gain", false)) {
            dev.nebula.client.sound.NebulaSounds.play(dev.nebula.client.sound.NebulaSounds.Kind.TICK, "nebula_purple");
        }
        cy += 28;
        cy = ui.section("Movement feedback (experimental)", px, cy, pw);
        ui.card(px, cy, pw, 28, 7, false);
        ui.text("Sprint start", px + 8, cy + 9, Ui.TEXT);
        boolean sprintFeedback = ui.toggle("soundify:sprint-feedback", px + pw - 29, cy + 6, cfg.soundifySprintFeedback);
        if (sprintFeedback != cfg.soundifySprintFeedback) {
            cfg.soundifySprintFeedback = sprintFeedback;
            if (cfg.autoSave) NebulaConfig.save();
        }
        cy += 34;
        cy = ui.paragraph("Adds a local switch sound when sprinting starts. Vanilla audio is unchanged.", px + 2, cy, pw - 4, Ui.DIM) + 6;
        if (ui.button("soundify:preview-sprint", px, cy, pw, 22, "Preview sprint feedback", false)) {
            dev.nebula.client.sound.NebulaSounds.play(dev.nebula.client.sound.NebulaSounds.Kind.SWITCH, "nebula_purple");
        }
        cy += 28;
        cy = ui.section("Additional movement feedback", px, cy, pw);
        ui.card(px, cy, pw, 28, 7, false);
        ui.text("Jump rise", px + 8, cy + 9, Ui.TEXT);
        boolean jumpFeedback = ui.toggle("soundify:jump-feedback", px + pw - 29, cy + 6, cfg.soundifyJumpFeedback);
        if (jumpFeedback != cfg.soundifyJumpFeedback) {
            cfg.soundifyJumpFeedback = jumpFeedback;
            if (cfg.autoSave) NebulaConfig.save();
        }
        cy += 34;
        ui.card(px, cy, pw, 28, 7, false);
        ui.text("Landing after rise", px + 8, cy + 9, Ui.TEXT);
        boolean landingFeedback = ui.toggle("soundify:landing-feedback", px + pw - 29, cy + 6, cfg.soundifyLandingFeedback);
        if (landingFeedback != cfg.soundifyLandingFeedback) {
            cfg.soundifyLandingFeedback = landingFeedback;
            if (cfg.autoSave) NebulaConfig.save();
        }
        cy += 34;
        ui.card(px, cy, pw, 28, 7, false);
        ui.text("Sneak transition", px + 8, cy + 9, Ui.TEXT);
        boolean sneakFeedback = ui.toggle("soundify:sneak-feedback", px + pw - 29, cy + 6, cfg.soundifySneakFeedback);
        if (sneakFeedback != cfg.soundifySneakFeedback) {
            cfg.soundifySneakFeedback = sneakFeedback;
            if (cfg.autoSave) NebulaConfig.save();
        }
        cy += 34;
        cy = ui.paragraph("Experimental movement transitions. Jump and landing use ground and vertical motion; not every rise is a jump.", px + 2, cy, pw - 4, Ui.DIM) + 6;
        ui.card(px, cy, pw, 28, 7, false);
        ui.text("Swimming start", px + 8, cy + 9, Ui.TEXT);
        boolean swimFeedback = ui.toggle("soundify:swim-feedback", px + pw - 29, cy + 6, cfg.soundifySwimFeedback);
        if (swimFeedback != cfg.soundifySwimFeedback) {
            cfg.soundifySwimFeedback = swimFeedback;
            if (cfg.autoSave) NebulaConfig.save();
        }
        cy += 34;
        ui.card(px, cy, pw, 28, 7, false);
        ui.text("Elytra glide start", px + 8, cy + 9, Ui.TEXT);
        boolean elytraFeedback = ui.toggle("soundify:elytra-feedback", px + pw - 29, cy + 6, cfg.soundifyElytraFeedback);
        if (elytraFeedback != cfg.soundifyElytraFeedback) {
            cfg.soundifyElytraFeedback = elytraFeedback;
            if (cfg.autoSave) NebulaConfig.save();
        }
        cy += 34;
        if (ui.button("soundify:preview-jump", px, cy, pw, 22, "Preview Jump", false)) {
            dev.nebula.client.sound.NebulaSounds.play(dev.nebula.client.sound.NebulaSounds.Kind.SWITCH, "nebula_purple");
        }
        cy += 28;
        if (ui.button("soundify:preview-landing", px, cy, pw, 22, "Preview Landing", false)) {
            dev.nebula.client.sound.NebulaSounds.play(dev.nebula.client.sound.NebulaSounds.Kind.TICK, "nebula_purple");
        }
        cy += 28;
        if (ui.button("soundify:preview-sneak", px, cy, pw, 22, "Preview Sneak", false)) {
            dev.nebula.client.sound.NebulaSounds.play(dev.nebula.client.sound.NebulaSounds.Kind.SWITCH, "nebula_purple");
        }
        cy += 28;
        if (ui.button("soundify:preview-swim", px, cy, pw, 22, "Preview Swimming", false)) {
            dev.nebula.client.sound.NebulaSounds.play(dev.nebula.client.sound.NebulaSounds.Kind.SWITCH, "nebula_purple");
        }
        cy += 28;
        if (ui.button("soundify:preview-elytra", px, cy, pw, 22, "Preview Elytra", false)) {
            dev.nebula.client.sound.NebulaSounds.play(dev.nebula.client.sound.NebulaSounds.Kind.SWITCH, "nebula_purple");
        }
        cy += 28;
        ui.card(px, cy, pw, 28, 7, false);
        ui.text("Item use start", px + 8, cy + 9, Ui.TEXT);
        boolean itemuseFeedback = ui.toggle("soundify:itemuse-feedback", px + pw - 29, cy + 6, cfg.soundifyItemUseFeedback);
        if (itemuseFeedback != cfg.soundifyItemUseFeedback) {
            cfg.soundifyItemUseFeedback = itemuseFeedback;
            if (cfg.autoSave) NebulaConfig.save();
        }
        cy += 34;
        if (ui.button("soundify:preview-itemuse", px, cy, pw, 22, "Preview Item use start", false)) {
            dev.nebula.client.sound.NebulaSounds.play(dev.nebula.client.sound.NebulaSounds.Kind.TICK, "nebula_purple");
        }
        cy += 28;
        ui.card(px, cy, pw, 28, 7, false);
        ui.text("Water exit", px + 8, cy + 9, Ui.TEXT);
        boolean waterexitFeedback = ui.toggle("soundify:waterexit-feedback", px + pw - 29, cy + 6, cfg.soundifyWaterExitFeedback);
        if (waterexitFeedback != cfg.soundifyWaterExitFeedback) {
            cfg.soundifyWaterExitFeedback = waterexitFeedback;
            if (cfg.autoSave) NebulaConfig.save();
        }
        cy += 34;
        if (ui.button("soundify:preview-waterexit", px, cy, pw, 22, "Preview Water exit", false)) {
            dev.nebula.client.sound.NebulaSounds.play(dev.nebula.client.sound.NebulaSounds.Kind.TICK, "nebula_purple");
        }
        cy += 28;
        ui.card(px, cy, pw, 28, 7, false);
        ui.text("Footstep feedback", px + 8, cy + 9, Ui.TEXT);
        boolean footsteps = ui.toggle("soundify:footsteps", px + pw - 29, cy + 6, cfg.soundifyFootstepFeedback);
        if (footsteps != cfg.soundifyFootstepFeedback) {
            cfg.soundifyFootstepFeedback = footsteps;
            if (cfg.autoSave) NebulaConfig.save();
        }
        cy += 34;
        ui.card(px, cy, pw, 28, 7, false);
        ui.text("Item use finished", px + 8, cy + 9, Ui.TEXT);
        boolean finish = ui.toggle("soundify:item-finish", px + pw - 29, cy + 6, cfg.soundifyItemFinishFeedback);
        if (finish != cfg.soundifyItemFinishFeedback) {
            cfg.soundifyItemFinishFeedback = finish;
            if (cfg.autoSave) NebulaConfig.save();
        }
        cy += 34;
        ui.card(px, cy, pw, 28, 7, false);
        ui.text("Item use interrupted", px + 8, cy + 9, Ui.TEXT);
        boolean cancel = ui.toggle("soundify:item-cancel", px + pw - 29, cy + 6, cfg.soundifyItemCancelFeedback);
        if (cancel != cfg.soundifyItemCancelFeedback) {
            cfg.soundifyItemCancelFeedback = cancel;
            if (cfg.autoSave) NebulaConfig.save();
        }
        cy += 34;
        cy = ui.section("Feedback controls", px, cy, pw);
        if (ui.button("soundify:reset-feedback", px, cy, pw, 22, "Disable experimental feedback", false)) {
            cfg.soundifyAttackFeedback = false;
            cfg.soundifyInventoryFeedback = false;
            cfg.soundifyHotbarFeedback = false;
            cfg.soundifyDropFeedback = false;
            cfg.soundifyArmorFeedback = false;
            cfg.soundifyInventoryGainFeedback = false;
            cfg.soundifySprintFeedback = false;
            cfg.soundifyJumpFeedback = false;
            cfg.soundifyLandingFeedback = false;
            cfg.soundifySneakFeedback = false;
            cfg.soundifySwimFeedback = false;
            cfg.soundifyElytraFeedback = false;
            cfg.soundifyItemUseFeedback = false;
            cfg.soundifyWaterExitFeedback = false;
            cfg.soundifyFootstepFeedback = false;
            cfg.soundifyItemFinishFeedback = false;
            cfg.soundifyItemCancelFeedback = false;
            if (cfg.autoSave) NebulaConfig.save();
        }
        cy += 28;
        if (ui.button("soundify:preview-attack", px, cy, pw, 22, "Preview attack feedback", false)) {
            dev.nebula.client.sound.NebulaSounds.play(dev.nebula.client.sound.NebulaSounds.Kind.CLICK, "nebula_purple");
        }
        cy += 28;
        cy = ui.paragraph("Feedback is local and additive. Disabling it leaves vanilla audio unchanged.", px + 2, cy, pw - 4, Ui.DIM) + 6;
        cy = ui.section("Integration map", px, cy, pw);
        String[] groups = {
            "Audio replacement", "UI volume and pitch", "Combat sounds",
            "Movement sounds", "Item sounds", "Inventory sounds",
            "GUI sounds", "World sounds", "Network sounds",
            "Effects", "Bedwars and chat", "Profiles"
        };
        for (int i = 0; i < groups.length; i++) {
            ui.card(px, cy, pw, 25, 7, false);
            ui.text(ui.fit(groups[i], pw - 85), px + 8, cy + 8, Ui.TEXT);
            ui.textRight(i == 1 ? "Active" : (i == 2 || i == 4 || i == 5) ? "Experimental" : "Pending", px + pw - 8, cy + 8, i == 1 ? Ui.TEXT : Ui.DIM);
            cy += 29;
        }
        if (ui.button("soundify:hub", px, cy, pw, 22, "Back to Nebula Hub", false)) {
            st.page = Page.HUB;
        }
        cy += 28;
        ui.endScroll(id, x, y, w, h, cy);
    }
}
