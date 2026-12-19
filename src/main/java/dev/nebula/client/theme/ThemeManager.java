package dev.nebula.client.theme;

import dev.nebula.client.config.NebulaConfig;

import java.util.List;

/** Built-in themes plus the editable "Custom Gradient" theme with live preview + explicit save. */
public final class ThemeManager {
    public static final String CUSTOM_ID = "custom_gradient";

    public static final List<Theme> BUILT_IN = List.of(
            new Theme("nebula_aurora", "Nebula Aurora", 0x21113D, 0x090512, 0xA78BFA, 0x7C3AED),
            new Theme("nebula_purple", "Nebula Purple", 0x1E0C3A, 0x08040F, 0xA855F7, 0x7C3AED),
            new Theme("midnight_violet", "Midnight Violet", 0x161233, 0x050612, 0x8B7CFF, 0x5B4BDB),
            new Theme("dark_magenta", "Dark Magenta", 0x2E0B2B, 0x0C040C, 0xE040C8, 0xA0188C),
            new Theme("deep_space", "Deep Space", 0x160F30, 0x050411, 0xA78BFA, 0x7C3AED),
            new Theme("amoled_black", "AMOLED Black", 0x000000, 0x000000, 0xB7A2FF, 0x7C3AED));

    /** Unsaved custom colours being edited (bg, accent, gradient). Null when not editing. */
    private static int[] draft;

    private ThemeManager() {}

    public static Theme current() {
        NebulaConfig c = NebulaConfig.get();
        Theme selected = CUSTOM_ID.equals(c.theme) ? custom() : BUILT_IN.stream()
                .filter(t -> t.id().equals(c.theme)).findFirst().orElse(BUILT_IN.get(0));
        if (!"light".equals(c.appearance)) return selected;

        // Light appearance changes surfaces only; the selected accent theme is preserved.
        int top = mixRgb(selected.bgTop(), 0xF7F5FC, 0.88f);
        int bottom = mixRgb(selected.bgBottom(), 0xEAE6F2, 0.90f);
        return new Theme(selected.id(), selected.name(), top, bottom,
                selected.accent(), selected.accent2());
    }

    /** Theme shown for the card list (always the committed custom values). */
    public static Theme custom() {
        NebulaConfig c = NebulaConfig.get();
        int bg = draft != null ? draft[0] : c.customBg;
        int accent = draft != null ? draft[1] : c.customAccent;
        int grad = draft != null ? draft[2] : c.customGradient;
        return new Theme(CUSTOM_ID, "Custom Gradient", bg, mixRgb(bg, 0x000000, 0.55f), accent, grad);
    }

    public static boolean hasDraft() {
        return draft != null;
    }

    /** @param slot 0 = background, 1 = accent, 2 = gradient end */
    public static int draftColor(int slot) {
        NebulaConfig c = NebulaConfig.get();
        if (draft != null) return draft[slot];
        return slot == 0 ? c.customBg : slot == 1 ? c.customAccent : c.customGradient;
    }

    public static void setDraftColor(int slot, int rgb) {
        if (draft == null) {
            NebulaConfig c = NebulaConfig.get();
            draft = new int[] {c.customBg, c.customAccent, c.customGradient};
        }
        draft[slot] = rgb & 0xFFFFFF;
    }

    /** "Save theme": commits the draft to the config file. */
    public static void commitDraft() {
        if (draft == null) return;
        NebulaConfig c = NebulaConfig.get();
        c.customBg = draft[0];
        c.customAccent = draft[1];
        c.customGradient = draft[2];
        draft = null;
        NebulaConfig.save();
    }

    public static void discardDraft() {
        draft = null;
    }

    public static int mixRgb(int a, int b, float t) {
        int r = (int) (((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
        int g = (int) (((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
        int bl = (int) ((a & 255) * (1 - t) + (b & 255) * t);
        return (r << 16) | (g << 8) | bl;
    }
}
