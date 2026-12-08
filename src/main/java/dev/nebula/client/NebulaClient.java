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
import dev.nebula.client.visual.lyrics.LyricsLookupService;
import dev.nebula.client.visual.lyrics.LyricsMobileBridge;
import dev.nebula.client.visual.lyrics.LyricsTrack;
import dev.nebula.client.visual.lyrics.SpotifyPlaybackBridge;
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
    private static final LyricsLookupService LYRICS_LOOKUP = new LyricsLookupService();
    private static final LyricsMobileBridge LYRICS_MOBILE = new LyricsMobileBridge();

    public static LyricsLookupService lyricsLookup() {
        return LYRICS_LOOKUP;
    }

    public static LyricsMobileBridge lyricsMobileBridge() {
        return LYRICS_MOBILE;
    }

    @Override
    public void onInitializeClient() {
        NebulaConfig.load();
        PremiumLicense.initialize();

        NebulaKeybinds.register();
        NebulaFeatureRuntime.initialize();
        NebulaServerFeatures.initialize();
        NebulaPacketRuntime.initialize();
        CustomSkyAssets.initialize();
        CyberspaceRenderer.initialize();
        CyberspaceSkyRenderer.initialize();
        CyberspaceAtmosphereRenderer.initialize();
        OreScannerRenderer.initialize();
        LYRICS_MOBILE.start();

        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            CustomSkyTextureCache.close(client);
            dev.nebula.client.visual.sky.CustomSkyPreview.close();
            CustomSkyRenderer.close();
            OreScannerRenderer.close();
            LYRICS_LOOKUP.close();
            LYRICS_MOBILE.close();
        });

        boolean[] firstOptionsSync = {false};
        int[] spotifySyncTicks = {0};
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (++spotifySyncTicks[0] >= 100) {
                spotifySyncTicks[0] = 0;
                if (SpotifyPlaybackBridge.connected()) {
                    SpotifyPlaybackBridge.refreshPlaybackState();
                }
            }
            LyricsTrack currentTrack = LYRICS_MOBILE.latest();
            if (currentTrack != null) {
                LYRICS_LOOKUP.request(currentTrack);
            } else {
                LYRICS_LOOKUP.clear();
            }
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
