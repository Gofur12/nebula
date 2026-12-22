package dev.nebulamusicmusic.render;

import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;

/**
 * Small reflection-safe API used by Nebula Client's HUD settings page.
 * The Music Hub remains the owner of the existing hotbar renderer and config.
 */
public final class HotbarSettingsBridge {
    private HotbarSettingsBridge() {
    }

    public static boolean enabled() {
        NebulaConfig config = ConfigManager.get();
        return config != null && config.enabled && config.customHotbar;
    }

    public static int style() {
        NebulaConfig config = ConfigManager.get();
        return config == null ? 1 : Math.max(1, Math.min(2, config.hotbarStyle));
    }

    public static void setEnabled(boolean enabled) {
        NebulaConfig config = ConfigManager.get();
        if (config == null) return;
        config.customHotbar = enabled;
        ConfigManager.save();
    }

    public static void setStyle(int style) {
        NebulaConfig config = ConfigManager.get();
        if (config == null) return;
        config.hotbarStyle = Math.max(1, Math.min(2, style));
        ConfigManager.save();
    }
}
