package dev.nebula.client.ui;

import dev.nebula.client.ui.render.Icons;

/** Main navigation entries shared by the portrait and landscape layouts. */
public enum Page {
    MAIN_MENU("Main Menu", "Return to the launch screen", Icons.GLOBE, true),
    HOME("Home", "Overview of your Nebula setup", Icons.HOME, true),
    RENDERER("Renderer", "Visual module preferences", Icons.EYE, true),
    COMBAT("Combat HUD", "Combat counters and visual indicators", Icons.CROSSHAIR, true),
    MOVEMENT("Movement", "Movement indicators and options", Icons.WIND, true),
    PLAYER("Player", "Player HUD preferences", Icons.PLAYER, true),
    PERFORMANCE("Performance", "Performance presets and live monitor", Icons.BOLT, true),
    HUD_EDITOR("HUD Editor", "Build and tune your in-game layout", Icons.LAYOUT, true),
    COSMETIC("Cosmetic", "Walk, run, jump and fall trails", Icons.GLOBE, true),
    CYBERSPACE("Cyberspace", "Nebula effects and ambient visuals", Icons.BOLT, true),
    CUSTOM_SKY("Custom Sky", "Personalize sky and atmosphere", Icons.EYE, true),
    AUTOMATION("Auto", "Trigger Bot, Auto Farm and Auto Mining (Server Policy Gate)", Icons.CROSSHAIR, true),
    MACRO("Macro", "Hotbar macros (Server Policy Gate)", Icons.BOLT, true),
    PVP("PvP", "Auras, traps, bow and gear modules (Server Policy Gate)", Icons.CROSSHAIR, true),
    CONFIG_MANAGER("Config Manager", "Save, load and manage profiles", Icons.SAVE, true),
    SETTINGS("Settings", "Theme, font, glass, scale and keys", Icons.GEAR, true),
    ABOUT("About", "Version and credits", Icons.INFO, true),
    KEYBIND("Keybind", "Change the open / close key", Icons.KEY, true);

    public final String title;
    public final String subtitle;
    public final Icons icon;
    public final boolean implemented;

    Page(String title, String subtitle, Icons icon, boolean implemented) {
        this.title = title;
        this.subtitle = subtitle;
        this.icon = icon;
        this.implemented = implemented;
    }

    public static Page byName(String n) {
        try {
            return valueOf(n);
        } catch (Exception e) {
            return MAIN_MENU;
        }
    }
}
