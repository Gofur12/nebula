package dev.nebula.client;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.input.NebulaKeybinds;
import dev.nebula.client.ui.NebulaScreen;
import dev.nebula.client.ui.pages.PerformancePage;
import dev.nebula.client.runtime.NebulaFeatureRuntime;
import dev.nebula.client.runtime.NebulaServerFeatures;
import dev.nebula.client.runtime.NebulaPacketRuntime;
import dev.nebula.client.visual.cosmetic.CosmeticAssetManager;
import dev.nebula.client.visual.cosmetic.CosmeticTextureManager;
import dev.nebula.client.visual.cosmetic.CosmeticLoadoutManager;
import dev.nebula.client.visual.cosmetic.CosmeticTransformStore;
import dev.nebula.client.visual.cosmetic.CosmeticRenderLayer;
import dev.nebula.client.visual.cosmetic.CosmeticTrail;
import dev.nebula.client.visual.sky.CustomSkyAssets;
import dev.nebula.client.ui.UiMode;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import dev.nebula.client.visual.sky.CustomSkyRenderer;
import dev.nebula.client.visual.sky.CyberspaceRenderer;
import dev.nebula.client.visual.VisualDiagnostics;
import dev.nebula.client.visual.sky.FallingStarsOverlay;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class NebulaClient implements ClientModInitializer {
    public static final String MOD_ID = "nebulaclient";
    public static final Logger LOGGER = LoggerFactory.getLogger("NebulaClient");

    @Override
    public void onInitializeClient() {
        NebulaConfig.load();
        CustomSkyAssets.initialize();
        int cosmetics = CosmeticAssetManager.reload();
        CosmeticLoadoutManager.reload();
        CosmeticTransformStore.reload();
        CosmeticRenderLayer.register();
        LOGGER.info("Loaded {} cosmetic definitions from {}", cosmetics, CosmeticAssetManager.directory());
        if (!CosmeticAssetManager.errors().isEmpty()) {
            LOGGER.warn("{} cosmetic asset(s) were rejected; inspect the cosmetic loader diagnostics",
                    CosmeticAssetManager.errors().size());
        }

        NebulaKeybinds.register();
        NebulaFeatureRuntime.initialize();
        NebulaServerFeatures.initialize();
        NebulaPacketRuntime.initialize();

        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            CustomSkyRenderer.close();
            CyberspaceRenderer.close();
            FallingStarsOverlay.close();
            CustomSkyAssets.close();
            CosmeticTransformStore.flush();
        });

        boolean[] firstOptionsSync = {false};
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            CustomSkyAssets.tick();
            CustomSkyRenderer.prepare(client);
            VisualDiagnostics.tick(client);
            CosmeticAssetManager.tick();
            CosmeticTextureManager.tick();
            CosmeticTransformStore.tick();
            CosmeticTrail.tick(client);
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
