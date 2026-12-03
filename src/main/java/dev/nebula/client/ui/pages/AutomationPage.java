package dev.nebula.client.ui.pages;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.runtime.NebulaAutomation;
import dev.nebula.client.runtime.NebulaPolicyGate;
import dev.nebula.client.runtime.NebulaPvp;
import dev.nebula.client.runtime.PvpModules;
import dev.nebula.client.ui.Page;
import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;

import java.util.ArrayList;
import java.util.List;

/** Gate status, allowlist editor and option sliders drawn above the Auto / Macro module cards. */
final class AutomationPage {
    private AutomationPage() {}

    static int header(Ui ui, UiState st, Page page, int px, int cy, int pw) {
        NebulaConfig cfg = ui.cfg;
        var status = NebulaPolicyGate.status();

        cy = ui.section("Automatic Server Detection", px, cy, pw);
        ServerData detectedServer = Minecraft.getInstance().getCurrentServer();
        String detectedAddress = NebulaPolicyGate.currentAddress();
        ui.card(px, cy, pw, 50, 8, status.allowed());
        ui.text(detectedServer == null ? "No multiplayer server" : "Detected server", px + 8, cy + 7, Ui.TEXT);
        ui.text(ui.fit(detectedAddress.isEmpty() ? "Singleplayer / not connected" : detectedAddress, pw - 16), px + 8, cy + 21, Ui.TEXT);
        ui.text(ui.fit(status.text(), pw - 16), px + 8, cy + 35, Ui.DIM);
        cy += 55;
        if (detectedServer != null && !detectedAddress.isEmpty() && !NebulaPolicyGate.currentServerApproved()) {
            if (ui.button("gate:approve-current", px, cy, pw, 22, "I confirm this server permits automation · Enable", false)) {
                NebulaPolicyGate.approveCurrentServer();
            }
            cy += 27;
        } else if (detectedServer != null && NebulaPolicyGate.currentServerApproved()) {
            if (ui.button("gate:revoke-current", px, cy, pw, 22, "Disable permission for this server", false)) {
                NebulaPolicyGate.removeFromAllowlist(detectedAddress);
                NebulaAutomation.stopAllAndDisable(Minecraft.getInstance());
            }
            cy += 27;
        }

        if (page == Page.AUTOMATION) {
            cy = ui.section("Auto Farm", px, cy, pw);
            ui.text(ui.fit("Status: " + NebulaAutomation.farmStatus(), pw - 6), px + 3, cy, Ui.DIM);
            cy += 14;
            cy = slider(ui, "auto:farm-radius", "Search radius around you", px, cy, pw,
                    cfg.farmRadius, 1, 12, " blocks", v -> cfg.farmRadius = v);
            cy = ui.paragraph("Fully automatic. Stand near your field and switch it on: it finds mature crops within the radius, "
                    + "walks to them, harvests, replants and moves on. Keep seeds in the hotbar. It skips crops it cannot reach "
                    + "without wading through water, and stops if another player is within 8 blocks, the inventory is full, "
                    + "or it meets lava or a ledge.",
                    px + 2, cy, pw - 4, Ui.DIM);
            cy += 4;
            cy = ui.section("Auto Mining: search list", px, cy, pw);
            ui.text(ui.fit("Status: " + NebulaAutomation.miningStatus(), pw - 6), px + 3, cy, Ui.DIM);
            cy += 14;
            // Ore list: tap to include or exclude. Two rows of four.
            int cw = (pw - 3 * 4) / 4;
            for (int i = 0; i < NebulaAutomation.ORE_NAMES.length; i++) {
                int bx = px + (i % 4) * (cw + 4);
                int by = cy + (i / 4) * 24;
                boolean on = (cfg.miningOres & (1 << i)) != 0;
                if (ui.button("auto:ore:" + i, bx, by, cw, 20, ui.fit(NebulaAutomation.ORE_NAMES[i], cw - 6), on)) {
                    cfg.miningOres ^= (1 << i);
                    if (cfg.autoSave) NebulaConfig.save();
                }
            }
            cy += 52;
            cy = slider(ui, "auto:mine-radius", "Search radius", px, cy, pw,
                    cfg.miningSearchRadius, 8, 24, " blocks", v -> cfg.miningSearchRadius = v);
            cy = toggleRow(ui, "auto:mine-explore", "Explore when no ore is visible", px, cy, pw,
                    cfg.miningExplore, v -> cfg.miningExplore = v);
            String[] dirs = {"North", "East", "South", "West"};
            if (ui.button("auto:mine-dir", px, cy, pw, 22, "Explore direction: " + dirs[cfg.miningDirection] + "  ·  Change", false)) {
                cfg.miningDirection = (cfg.miningDirection + 1) % dirs.length;
                if (cfg.autoSave) NebulaConfig.save();
            }
            cy += 28;
            cy = slider(ui, "auto:mine-health", "Stop at or below health", px, cy, pw,
                    cfg.miningMinHealth, 2, 19, " half-hearts", v -> cfg.miningMinHealth = v);
            cy = slider(ui, "auto:mine-tool", "Stop when tool has this many uses left", px, cy, pw,
                    cfg.miningMinDurability, 5, 100, " uses", v -> cfg.miningMinDurability = v);
            cy = ui.paragraph("Pick the ores to look for. The bot only targets ores it could actually see from where it stands "
                    + "(line of sight, loaded chunks, no x-ray), then tunnels to the nearest one with stairs and mines it. "
                    + "It stops at fluid, unbreakable blocks or a missing floor. Hold a pickaxe.",
                    px + 2, cy, pw - 4, Ui.DIM);
            cy += 4;
            cy = ui.section("Trigger Bot", px, cy, pw);
            ui.text("Status: " + NebulaAutomation.triggerStatus(), px + 3, cy, Ui.DIM);
            cy += 14;
            cy = slider(ui, "auto:trigger-delay", "Fixed delay on target", px, cy, pw,
                    cfg.triggerDelay, 0, 20, " ticks", v -> cfg.triggerDelay = v);
            cy = slider(ui, "auto:trigger-dist", "Max distance (vanilla reach is 3)", px, cy, pw,
                    cfg.triggerMaxDistance, 1, 3, " blocks", v -> cfg.triggerMaxDistance = v);
            cy = toggleRow(ui, "auto:trigger-weapon", "Only while holding a weapon", px, cy, pw,
                    cfg.triggerOnlyWeapon, v -> cfg.triggerOnlyWeapon = v);
            cy = toggleRow(ui, "auto:trigger-players", "Also target players", px, cy, pw,
                    cfg.triggerPlayers, v -> cfg.triggerPlayers = v);
            cy = listEditor(ui, "auto:friends", "Friends (never attacked)", "Player name",
                    cfg.triggerFriends, px, cy, pw, false);
        } else if (page == Page.PVP) {
            cy = pvpOptions(ui, px, cy, pw);
        } else {
            cy = ui.section("Macro timing", px, cy, pw);
            ui.text("Status: " + NebulaAutomation.macroStatus(), px + 3, cy, Ui.DIM);
            cy += 14;
            cy = slider(ui, "macro:delay", "Delay between steps", px, cy, pw,
                    cfg.macroStepDelay, 1, 20, " ticks", v -> cfg.macroStepDelay = v);
            if (page == Page.MACRO) {
                if (ui.button("macro:run-end-crystal", px, cy, pw, 22, "Run End Crystal Macro", true)) {
                    NebulaAutomation.runMacro(NebulaAutomation.MACRO_CRYSTAL);
                }
                cy += 27;
            }
            cy = ui.section("Crystal Assist", px, cy, pw);
            ui.text(ui.fit("Status: " + NebulaAutomation.crystalStatus(), pw - 6), px + 3, cy, Ui.DIM);
            cy += 14;
            cy = ui.paragraph("Keep an end crystal and obsidian in your hotbar. Hold right click with the crystal selected and aim at a block: "
                    + "it swaps to obsidian, places it, swaps back and places the crystal, and repeats while you hold. "
                    + "Same delay as the macros. It does not aim for you and does not attack the crystal.",
                    px + 2, cy, pw - 4, Ui.DIM);
            cy += 4;
        }

        cy = ui.section("Approved server profiles", px, cy + 2, pw);
        for (String entry : new ArrayList<>(cfg.serverAllowlist)) {
            ui.card(px, cy, pw, 22, 6, entry.equalsIgnoreCase(detectedAddress));
            ui.text(ui.fit(entry, pw - 64), px + 8, cy + 7, Ui.TEXT);
            if (ui.button("gate:rm:" + entry, px + pw - 52, cy + 2, 48, 18, "Remove", false)) {
                NebulaPolicyGate.removeFromAllowlist(entry);
                if (entry.equalsIgnoreCase(detectedAddress)) NebulaAutomation.stopAllAndDisable(Minecraft.getInstance());
            }
            cy += 25;
        }
        if (cfg.serverAllowlist.isEmpty()) cy = ui.paragraph("No approved server profiles yet. Join a server and confirm its rules permit automation.", px + 3, cy, pw - 6, Ui.DIM);
        cy = ui.paragraph("The server address is detected automatically. A detected address is not proof of permission: approve only after checking that server's rules or asking its administrator. Nebula does not bypass anti-cheat. Automation stops when you change world or server; the Panic keybind (Controls > Nebula Client) stops everything at once.",
                px + 2, cy, pw - 4, Ui.DIM);
        return cy + 6;
    }

    /** PvP timing plus the option block of every enabled PvP module. */
    private static int pvpOptions(Ui ui, int px, int cy, int pw) {
        NebulaConfig cfg = ui.cfg;
        cy = ui.section("PvP timing", px, cy, pw);
        for (PvpModules.Opt o : PvpModules.SHARED) cy = pvpOption(ui, o, px, cy, pw);
        for (PvpModules.Mod m : PvpModules.MODULES) {
            if (!cfg.moduleStates.getOrDefault(m.id(), false)) continue;
            cy = ui.section(m.name(), px, cy + 2, pw);
            ui.text(ui.fit("Status: " + NebulaPvp.status(m.id()), pw - 6), px + 3, cy, Ui.DIM);
            cy += 14;
            for (PvpModules.Opt o : m.opts()) cy = pvpOption(ui, o, px, cy, pw);
        }
        cy = ui.paragraph("Modules appear here when switched on. Every PvP module is off by default and only runs in singleplayer, "
                + "your own LAN world, or a server you approved above. Attacks stay inside vanilla reach, view turns use the real camera, "
                + "and nothing is hidden, spoofed or randomised. Damage numbers are estimates (full exposure, no blocks in the way). "
                + "Panic (Controls > Nebula Client) stops and switches off everything.",
                px + 2, cy, pw - 4, Ui.DIM);
        return cy + 4;
    }

    private static int pvpOption(Ui ui, PvpModules.Opt o, int px, int cy, int pw) {
        int v = PvpModules.get(o.key());
        if (o.choices() != null) {
            if (ui.button("pvp:" + o.key(), px, cy, pw, 22, o.label() + ": " + o.choices()[v] + "  ·  Change", false)) {
                PvpModules.set(o.key(), (v + 1) % o.choices().length);
                if (ui.cfg.autoSave) NebulaConfig.save();
            }
            return cy + 28;
        }
        if (o.min() == 0 && o.max() == 1) {
            return toggleRow(ui, "pvp:" + o.key(), o.label(), px, cy, pw, v != 0, b -> PvpModules.set(o.key(), b ? 1 : 0));
        }
        return slider(ui, "pvp:" + o.key(), o.label(), px, cy, pw, v, o.min(), o.max(), o.suffix(), nv -> PvpModules.set(o.key(), nv));
    }

    private interface IntSink { void accept(int v); }
    private interface BoolSink { void accept(boolean v); }

    private static int slider(Ui ui, String id, String label, int x, int y, int w,
                              int value, int min, int max, String suffix, IntSink sink) {
        ui.text(label, x + 3, y + 1, Ui.TEXT);
        int next = ui.slider(id, x + 4, y + 15, w - 58, value, min, max);
        ui.textRight(next + suffix, x + w - 3, y + 16, Ui.DIM);
        if (next != value) {
            sink.accept(next);
            if (ui.cfg.autoSave) NebulaConfig.save();
        }
        return y + 32;
    }

    private static int toggleRow(Ui ui, String id, String label, int x, int y, int w, boolean value, BoolSink sink) {
        ui.card(x, y, w, 24, 7, value);
        ui.text(label, x + 8, y + 7, Ui.TEXT);
        boolean next = ui.toggle(id, x + w - 29, y + 6, value);
        if (next != value) {
            sink.accept(next);
            if (ui.cfg.autoSave) NebulaConfig.save();
        }
        return y + 29;
    }

    /** Small add/remove list; {@code gate} also offers "Add current server". */
    private static int listEditor(Ui ui, String id, String title, String hint, List<String> list,
                                  int x, int y, int w, boolean gate) {
        y = ui.section(title, x, y + 2, w);
        int addW = 48;
        StringBuilder sb = ui.textField(id + ":field", x, y, w - addW - 6, 21, hint);
        if (ui.button(id + ":add", x + w - addW, y, addW, 21, "Add", true)) {
            String v = sb.toString().trim();
            if (!v.isEmpty()) {
                boolean added = gate ? NebulaPolicyGate.addToAllowlist(v) : addPlain(list, v);
                if (added) sb.setLength(0);
                if (!gate && ui.cfg.autoSave) NebulaConfig.save();
            }
        }
        y += 26;
        for (String entry : new ArrayList<>(list)) {
            ui.card(x, y, w, 22, 6, false);
            ui.text(ui.fit(entry, w - 64), x + 8, y + 7, Ui.TEXT);
            if (ui.button(id + ":rm:" + entry, x + w - 52, y + 2, 48, 18, "Remove", false)) {
                if (gate) NebulaPolicyGate.removeFromAllowlist(entry);
                else { list.remove(entry); if (ui.cfg.autoSave) NebulaConfig.save(); }
            }
            y += 25;
        }
        if (list.isEmpty()) y = ui.paragraph("Empty.", x + 3, y, w - 6, Ui.DIM);
        return y + 4;
    }

    private static boolean addPlain(List<String> list, String v) {
        for (String e : list) if (e.equalsIgnoreCase(v)) return false;
        list.add(v);
        return true;
    }
}
