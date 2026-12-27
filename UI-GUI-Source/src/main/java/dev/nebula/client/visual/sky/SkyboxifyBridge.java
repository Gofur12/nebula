package dev.nebula.client.visual.sky;

import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;

/** Keeps the bundled Skyboxify mod's "enabled" option in step with the Anime Sky toggle. */
public final class SkyboxifyBridge {
    private static boolean failed;

    private SkyboxifyBridge() {}

    public static void sync() {
        if (failed) return;
        try {
            Object api = Class.forName("btw.lowercase.skyboxify.api.SkyboxifyImpl")
                    .getMethod("getInstance").invoke(null);
            Object config = Class.forName("btw.lowercase.skyboxify.api.SkyboxifyApi")
                    .getMethod("getConfig").invoke(api);
            config.getClass().getField("enabled").setBoolean(config, NebulaConfig.get().animeSkyEnabled);
        } catch (ReflectiveOperationException | LinkageError e) {
            failed = true; // log once, not every tick
            NebulaClient.LOGGER.warn("Could not switch Skyboxify on or off", e);
        }
    }
}
