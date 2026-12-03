package dev.nebula.client.ui.pages;

import com.mojang.blaze3d.platform.InputConstants;
import dev.nebula.client.input.NebulaKeybinds;
import dev.nebula.client.runtime.NebulaAutomation;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;

/** Shared keybind controls used by the Keybind page and the Settings page. */
public final class KeybindPanel {
    private KeybindPanel() {}

    // Module-key state. The open key keeps its own state in UiState.
    private static String listeningModule;
    private static String pendingModule;
    private static int pendingModuleKey = -1;
    private static String moduleMessage = "";
    private static boolean moduleMessageError;

    /** @return the y below the panel. */
    public static int render(Ui ui, UiState st, int x, int y, int w) {
        boolean listeningOpen = st.listeningKey && listeningModule == null;
        ui.card(x, y, w, 58, 10, listeningOpen);
        ui.text("Open / Close Nebula Client", x + 10, y + 8, Ui.TEXT);
        String label = listeningOpen ? "Press any key..." : NebulaKeybinds.displayName();
        int bw = Math.min(110, w - 20);
        if (ui.button("kb:bind", x + 10, y + 26, bw, 22, label, listeningOpen)) {
            listeningModule = null;
            st.listeningKey = !listeningOpen;
            st.pendingConflictKey = -1;
            st.keyMessage = "";
        }
        int rw = w - bw - 30;
        if (rw > 40 && ui.button("kb:reset", x + 20 + bw, y + 26, rw, 22, "Reset", false)) {
            NebulaKeybinds.resetToDefault();
            st.listeningKey = false;
            st.pendingConflictKey = -1;
            st.keyMessage = "Reset to default (" + NebulaKeybinds.displayName() + ")";
            st.keyMessageError = false;
        }
        int cy = y + 66;
        if (st.pendingConflictKey >= 0) {
            cy = ui.paragraph(st.keyMessage, x + 4, cy, w - 8, Ui.ERROR);
            if (ui.button("kb:force", x, cy + 2, w, 20, "Bind anyway", false)) {
                NebulaKeybinds.bind(st.pendingConflictKey);
                st.keyMessage = "Bound to " + NebulaKeybinds.displayName();
                st.keyMessageError = false;
                st.pendingConflictKey = -1;
            }
            cy += 26;
        } else if (!st.keyMessage.isEmpty()) {
            cy = ui.paragraph(st.keyMessage, x + 4, cy, w - 8, st.keyMessageError ? Ui.ERROR : Ui.OK);
        }
        return moduleKeys(ui, st, x, cy + 8, w);
    }

    /** One row per Auto / Trigger / Macro module with the same conflict detection as the open key. */
    private static int moduleKeys(Ui ui, UiState st, int x, int y, int w) {
        y = ui.section("Module keys", x, y, w);
        for (NebulaAutomation.KeyEntry e : NebulaAutomation.keyEntries()) {
            boolean listening = st.listeningKey && e.id().equals(listeningModule);
            ui.card(x, y, w, 26, 8, listening);
            ui.text(ui.fit(e.label(), w - 130), x + 8, y + 9, Ui.TEXT);
            String keyLabel = listening ? "Press a key..." : e.mapping().getTranslatedKeyMessage().getString();
            if (ui.button("kb:mod:" + e.id(), x + w - 118, y + 3, 76, 20, keyLabel, listening)) {
                listeningModule = listening ? null : e.id();
                st.listeningKey = !listening;
                pendingModule = null;
                moduleMessage = "";
            }
            if (ui.button("kb:modclear:" + e.id(), x + w - 38, y + 3, 34, 20, "Clear", false)) {
                NebulaAutomation.bindKey(e.id(), InputConstants.UNKNOWN);
                moduleMessage = e.label() + " key cleared";
                moduleMessageError = false;
            }
            y += 30;
        }
        if (pendingModule != null) {
            y = ui.paragraph(moduleMessage, x + 4, y, w - 8, Ui.ERROR);
            if (ui.button("kb:modforce", x, y + 2, w, 20, "Bind anyway", false)) {
                NebulaAutomation.bindKey(pendingModule, InputConstants.Type.KEYSYM.getOrCreate(pendingModuleKey));
                moduleMessage = "Key bound";
                moduleMessageError = false;
                pendingModule = null;
            }
            y += 26;
        } else if (!moduleMessage.isEmpty()) {
            y = ui.paragraph(moduleMessage, x + 4, y, w - 8, moduleMessageError ? Ui.ERROR : Ui.OK);
        }
        return y;
    }

    private static void captureModuleKey(UiState st, int keyCode) {
        String id = listeningModule;
        listeningModule = null;
        st.listeningKey = false;
        if (keyCode == 256 || id == null) return;   // Escape cancels
        KeyMapping self = null;
        for (NebulaAutomation.KeyEntry e : NebulaAutomation.keyEntries()) if (e.id().equals(id)) self = e.mapping();
        String name = InputConstants.Type.KEYSYM.getOrCreate(keyCode).getName();
        Minecraft mc = Minecraft.getInstance();
        if (mc.options != null) {
            for (KeyMapping other : mc.options.keyMappings) {
                if (other == self) continue;
                if (other.saveString().equals(name)) {
                    pendingModule = id;
                    pendingModuleKey = keyCode;
                    moduleMessage = "That key is already used by \""
                            + net.minecraft.client.resources.language.I18n.get(other.getName()) + "\".";
                    moduleMessageError = true;
                    return;
                }
            }
        }
        NebulaAutomation.bindKey(id, InputConstants.Type.KEYSYM.getOrCreate(keyCode));
        pendingModule = null;
        moduleMessage = "Key bound";
        moduleMessageError = false;
    }

    /** Called by the screen while "Press any key to bind" is active. */
    public static void captureKey(UiState st, int keyCode) {
        if (listeningModule != null) { captureModuleKey(st, keyCode); return; }
        if (keyCode == 256) { // escape cancels
            st.listeningKey = false;
            return;
        }
        String conflict = NebulaKeybinds.findConflict(keyCode);
        st.listeningKey = false;
        if (conflict != null) {
            st.pendingConflictKey = keyCode;
            st.keyMessage = "That key is already used by \"" + conflict + "\".";
            st.keyMessageError = true;
        } else {
            NebulaKeybinds.bind(keyCode);
            st.pendingConflictKey = -1;
            st.keyMessage = "Bound to " + NebulaKeybinds.displayName();
            st.keyMessageError = false;
        }
    }
}
