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
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class NebulaClient implements ClientModInitializer {
    public static final String MOD_ID = "nebulaclient";
    public static final Logger LOGGER = LoggerFactory.getLogger("NebulaClient");
    private static void registerInternalGuiPack() {
        FabricLoader.getInstance().getModContainer("nebula").ifPresent(container -> {
            boolean registered = ResourceLoader.registerBuiltinPack(
                    Identifier.fromNamespaceAndPath("nebula", "complete_gui"),
                    container,
                    Component.literal("Nebula Complete GUI"),
                    PackActivationType.ALWAYS_ENABLED
            );
            if (registered) {
                LOGGER.info("Registered hidden, always-enabled Nebula Complete GUI resource pack");
            } else {
                LOGGER.error("Failed to register Nebula Complete GUI resource pack");
            }
        });
    }

    /** Lewat refleksi: tipe layar di modul musik memakai nama intermediary. */
    private static void installMusicPages() {
        dev.nebulamusicmusic.gui.ClientPages.music = (parent, tab) ->
                NebulaScreen.music((net.minecraft.client.gui.screens.Screen) parent, tab);
    }

    @Override
    public void onInitializeClient() {
        NebulaConfig.load();
        dev.nebula.client.ai.NebulaAi.initialize();
        dev.nebula.client.ai.NebulaAiBridge.initialize();
        registerInternalGuiPack();
        PremiumLicense.initialize();

        NebulaKeybinds.register();
        dev.nebula.client.ui.SpatialFx.register();
        NebulaFeatureRuntime.initialize();
        NebulaServerFeatures.initialize();
        NebulaPacketRuntime.initialize();
        CustomSkyAssets.initialize();
        dev.nebula.client.visual.WorldOutlineRenderer.initialize();
        CyberspaceRenderer.initialize();
        CyberspaceSkyRenderer.initialize();
        CyberspaceAtmosphereRenderer.initialize();
        OreScannerRenderer.initialize();
        dev.nebula.client.cosmetic.CosmeticManager.initialize();
        installMusicPages();

        dev.nebula.client.streamruntime.StreamRuntime.get().start();
        dev.nebula.client.streamruntime.StreamRuntime.get()
                .onAccepted(dev.nebula.client.streamruntime.StreamPipelineFeed::accept);
        dev.nebula.client.streamruntime.LegacyStreamPipelineAdapter streamPipelineAdapter =
                new dev.nebula.client.streamruntime.LegacyStreamPipelineAdapter(
                        dev.nebulamusicmusic.streambridge.StreamBridgeManager.get().pipeline());
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            streamPipelineAdapter.close();
            dev.nebula.client.streamruntime.StreamRuntime.get().stop();
            CustomSkyTextureCache.close(client);
            dev.nebula.client.visual.sky.CustomSkyPreview.close();
            CustomSkyRenderer.close();
            OreScannerRenderer.close();
            dev.nebula.client.cosmetic.CosmeticManager.close();
        });

        boolean[] firstOptionsSync = {false};
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            dev.nebula.client.streamruntime.StreamRuntime.get().tick();
            dev.nebula.client.streamruntime.StreamNativeRequests.tick();
            if (!firstOptionsSync[0] && client.options != null) {
                PerformancePage.applyDistances(NebulaConfig.get());
                firstOptionsSync[0] = true;
            }
            dev.nebula.client.visual.sky.SkyboxifyBridge.sync();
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
