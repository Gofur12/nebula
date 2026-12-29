package dev.nebula.client.ui.pages;

import dev.nebula.client.ui.Page;
import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;

/** Central Nebula destination hub. Actions are routed by NebulaScreen after the page render. */
public final class HubPage {
    private HubPage() {}

    public static void render(Ui ui, UiState st, int x, int y, int w, int h) {
        String id = "scroll:nebula-hub";
        int top = ui.beginScroll(id, x, y, w, h);
        int px = x + 4;
        int pw = w - 14;
        int cy = top + 2;

        ui.card(px, cy, pw, 54, 11, true);
        ui.text("NEBULA HUB", px + 10, cy + 9, Ui.TEXT);
        ui.text("One place for your music, lyrics and live stream controls.", px + 10, cy + 24, Ui.DIM);
        ui.text("Shared Nebula theme  ·  Liquid Glass  ·  Adaptive layout", px + 10, cy + 39, Ui.dim(0.72f));
        cy += 62;

        cy = ui.section("Outline", px, cy, pw);
        String[] outlineIds = {"world_glow", "character_outline", "entity_highlight"};
        String[] outlineLabels = {"World Outline", "Character Outline", "Entity Outline"};
        for (int i = 0; i < outlineIds.length; i++) {
            String key = outlineIds[i];
            var cfg = dev.nebula.client.config.NebulaConfig.get();
            boolean current = dev.nebula.client.runtime.NebulaFeatureRuntime.enabled(key);
            ui.text(outlineLabels[i], px + 4, cy + 2, Ui.TEXT);
            boolean next = ui.toggle("hub:outline:" + key, px + pw - 30, cy, current);
            if (next != current) {
                cfg.moduleStates.put(key, next);
                dev.nebula.client.config.NebulaConfig.save();
            }
            cy += 26;
        }
        cy += 4;
        cy = ui.section("Survival HUD", px, cy, pw);
        int hudStyle = dev.nebula.client.hud.NebulaHudBars.style();
        ui.text("Crystal Wave", px + 4, cy + 2, Ui.TEXT);
        boolean crystal = ui.toggle("hub:hud:crystal", px + pw - 30, cy, hudStyle == 1);
        if (crystal != (hudStyle == 1)) dev.nebula.client.hud.NebulaHudBars.select(crystal ? 1 : 0);
        cy += 26;
        ui.text("Aurora Bar", px + 4, cy + 2, Ui.TEXT);
        boolean aurora = ui.toggle("hub:hud:aurora", px + pw - 30, cy, hudStyle == 2);
        if (aurora != (hudStyle == 2)) dev.nebula.client.hud.NebulaHudBars.select(aurora ? 2 : 0);
        cy += 30;
        cy = ui.section("Entertainment", px, cy, pw);
        if (ui.button("hub:music", px, cy, pw, 26, "Nebula Music", true)) {
            st.page = Page.MUSIC;
        }
        cy += 32;
        if (ui.button("hub:stream", px, cy, pw, 26, "Nebula Stream / Live", true)) {
            st.openStreamAdvanced = true;
        }
        cy += 32;

        cy = ui.section("Punchy", px, cy, pw);
        ui.text("Punchy animations", px + 4, cy + 2, Ui.TEXT);
        boolean punchy = dev.nebula.client.integration.PunchySettings.enabled();
        boolean nextPunchy = ui.toggle("hub:punchy:enabled", px + pw - 30, cy, punchy);
        if (nextPunchy != punchy) dev.nebula.client.integration.PunchySettings.setEnabled(nextPunchy);
        cy += 26;
        ui.text("Animation speed", px + 4, cy + 2, Ui.TEXT);
        int speed = dev.nebula.client.integration.PunchySettings.speed();
        int nextSpeed = ui.slider("hub:punchy:speed", px + 4, cy + 18, pw - 8, speed, 5, 70);
        if (nextSpeed != speed) dev.nebula.client.integration.PunchySettings.setSpeed(nextSpeed);
        cy += 42;
        cy = ui.section("Soundify", px, cy, pw);
        ui.text("Soundify ON / Vanilla OFF", px + 4, cy + 2, Ui.TEXT);
        boolean uiSounds = com.soundify.config.SoundifyUiSettings.enabled();
        boolean nextUi = ui.toggle("hub:soundify:ui", px + pw - 30, cy, uiSounds);
        if (nextUi != uiSounds) com.soundify.config.SoundifyUiSettings.setEnabled(nextUi);
        cy += 26;
        ui.text("Combat sounds", px + 4, cy + 2, Ui.TEXT);
        boolean combat = com.soundify.config.SoundifyUiSettings.combatEnabled();
        boolean nextCombat = ui.toggle("hub:soundify:combat", px + pw - 30, cy, combat);
        if (nextCombat != combat) com.soundify.config.SoundifyUiSettings.setCombatEnabled(nextCombat);
        cy += 26;
        if (ui.button("hub:soundify:test", px, cy, pw, 20, "Test combat sound", false)) {
            com.soundify.sound.SoundifyPlayback.combat("sword_swing", 1.0F, 1.0F);
        }
        cy += 26;
        cy = ui.section("Nebula controls", px, cy, pw);
        ui.card(px, cy, pw, 42, 9, false);
        ui.text("Appearance and interaction", px + 9, cy + 8, Ui.TEXT);
        ui.text("Both workspaces are being moved onto the shared Nebula design system.", px + 9, cy + 23, Ui.DIM);
        cy += 48;
        if (ui.button("hub:settings", px, cy, pw, 20, "Open Nebula UI Settings", false)) {
            st.page = Page.SETTINGS;
        }
        cy += 26;
        if (ui.button("hub:soundify", px, cy, pw, 20, "Soundify Settings", false)) {
            st.page = Page.SOUNDIFY;
        }
        cy += 26;
        ui.endScroll(id, x, y, w, h, cy);
    }
}
