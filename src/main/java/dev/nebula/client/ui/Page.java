package dev.nebula.client.ui;

import dev.nebula.client.ui.render.Icons;

/** Main navigation entries shared by the portrait and landscape layouts. */
public enum Page {
    MAIN_MENU("Main Menu", "Return to the launch screen", Icons.GLOBE, true),
    HOME("Home", "Overview of your Nebula setup", Icons.HOME, true),
    HUB("Nebula Hub", "Unified access to music and live stream tools", Icons.MUSIC, true),
    MUSIC("Music", "Open Nebula Music", Icons.MUSIC, true),
    ANIMATION_3D("3D Animation", "Punchy player animations", Icons.PLAYER, true),
    SOUNDIFY("Soundify", "Sound switches, volume and pitch", Icons.MUSIC, true),
    STREAM("Live Stream", "Live chat, song requests and stream alerts", Icons.GLOBE, true),
    VISUAL("Visual", "Visual modules", Icons.EYE, true),
    RENDERER("Renderer", "Renderer and HUD preferences", Icons.EYE, true),
    CUSTOM_SKY("Custom Sky", "Original sky presets, PNG library and time gradients", Icons.EYE, true),
    NEBULA_SKY_3D("Nebula Sky 3D", "Five animated spherical nebula texture layers", Icons.EYE, true),
    COMBAT("Combat HUD", "Combat counters and visual indicators", Icons.CROSSHAIR, true),
    MOVEMENT("Movement", "Movement indicators and options", Icons.WIND, true),
    PLAYER("Player", "Player HUD preferences", Icons.PLAYER, true),
    COSMETIC("Cosmetic", "Teddy, ears, hats and duckling: preview, XYZ editor and configs", Icons.PLAYER, true),
    PERFORMANCE("Performance", "Performance presets and live monitor", Icons.BOLT, true),
    CYBERSPACE("Cyberspace", "Animated digital ground field", Icons.BOLT, true),
    IRIS_SHADERS("Iris Shaders", "Shader pack status and Iris controls", Icons.EYE, true),
    HUD_EDITOR("HUD Editor", "Build and tune your in-game layout", Icons.LAYOUT, true),
    AUTOMATION("Auto", "Trigger Bot, Auto Farm and Auto Mining (Server Policy Gate)", Icons.CROSSHAIR, true),
    MACRO("Macro", "Hotbar macros (Server Policy Gate)", Icons.BOLT, true),
    PVP("PvP", "Auras, traps, bow and gear modules (Server Policy Gate)", Icons.CROSSHAIR, true),
    CONFIG_MANAGER("Config Manager", "Save, load and manage profiles", Icons.SAVE, true),
    SETTINGS("Settings", "Theme, font, glass, scale and keys", Icons.GEAR, true),
    ABOUT("About", "Version and credits", Icons.INFO, true),
    KEYBIND("Keybind", "Change the open / close key", Icons.KEY, true),
    PREMIUM_LICENSE("Premium", "Activate and validate Nebula Premium", Icons.INFO, true);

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

    /** Navigation excludes the retired PvP menu; retain its enum for old configs. */
    public static Page[] visibleValues() {
        return java.util.Arrays.stream(values()).filter(p -> p != PVP).toArray(Page[]::new);
    }

    public static Page byName(String n) {
        try {
            Page page = valueOf(n);
            return page == PVP ? MAIN_MENU : page;
        } catch (Exception e) {
            return MAIN_MENU;
        }
    }
}
