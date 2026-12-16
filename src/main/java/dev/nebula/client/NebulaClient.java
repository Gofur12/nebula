package dev.nebula.client;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.input.NebulaKeybinds;
import dev.nebula.client.ui.NebulaScreen;
import dev.nebula.client.ui.pages.PerformancePage;
import dev.nebula.client.visual.sky.CustomSkyAssets;
import dev.nebula.client.visual.sky.CustomSkyTextureCache;
import dev.nebula.client.visual.sky.CustomSkyRenderer;
import dev.nebula.client.visual.cyberspace.CyberspaceRenderer;
import dev.nebula.client.visual.cyberspace.CyberspaceSkyRenderer;
import dev.nebula.client.visual.cyberspace.CyberspaceAtmosphereRenderer;
import dev.nebula.client.visual.mining.OreScannerRenderer;
import dev.nebula.client.runtime.NebulaFeatureRuntime;
import dev.nebula.client.runtime.PremiumLicense;
import dev.nebula.client.runtime.NebulaServerFeatures;
import dev.nebula.client.runtime.NebulaPacketRuntime;
import dev.nebula.client.ui.UiMode;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class NebulaClient implements ClientModInitializer {
    public static final String MOD_ID = "nebulaclient";
    public static final Logger LOGGER = LoggerFactory.getLogger("NebulaClient");
    @Override
    public void onInitializeClient() {
        NebulaConfig.load();
        PremiumLicense.initialize();

        NebulaKeybinds.register();
        NebulaFeatureRuntime.initialize();
        NebulaServerFeatures.initialize();
        NebulaPacketRuntime.initialize();
        // LyricsZymuBridge owns the imported Music Hub and its Android media backend.
        // Do not start the legacy Nebula provider runtime as well: it binds the same
        // localhost receiver port and competes with the original Fix implementation.
        dev.nebula.client.music.LyricsZymuBridge.initialize();
        CustomSkyAssets.initialize();
        CyberspaceRenderer.initialize();
        CyberspaceSkyRenderer.initialize();
        CyberspaceAtmosphereRenderer.initialize();
        OreScannerRenderer.initialize();

        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            CustomSkyTextureCache.close(client);
            dev.nebula.client.visual.sky.CustomSkyPreview.close();
            CustomSkyRenderer.close();
            OreScannerRenderer.close();
        });

        boolean[] firstOptionsSync = {false};
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!firstOptionsSync[0] && client.options != null) {
                PerformancePage.applyDistances(NebulaConfig.get());
                firstOptionsSync[0] = true;
            }
            boolean pressed = false;
            // Drain every queued press so that a press made while a screen was open
            // can never re-open the menu afterwards.
            while (NebulaKeybinds.open().consumeClick()) {
                pressed = true;
            }
            if (pressed && client.screen == null && client.player != null) {
                client.setScreen(new NebulaScreen(UiMode.IN_GAME, null));
            }
        });
        LOGGER.info("Nebula Client initialised");
    }
}
