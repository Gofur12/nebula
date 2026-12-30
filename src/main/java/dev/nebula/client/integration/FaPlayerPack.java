package dev.nebula.client.integration;

import dev.nebula.client.config.NebulaConfig;
import net.minecraft.client.Minecraft;

/** Optional, local-only Fresh Animations player pack. */
public final class FaPlayerPack {
    private FaPlayerPack() {}
    public static boolean enabled() { return NebulaConfig.get().faPlayerEnabled; }
    public static void setEnabled(boolean value) {
        if (enabled() == value) return;
        NebulaConfig.get().faPlayerEnabled = value;
        NebulaConfig.save();
        Minecraft mc = Minecraft.getInstance();
        if (mc != null) mc.reloadResourcePacks();
    }
}
