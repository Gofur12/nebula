package Dev.lyricszymu;

import Dev.lyricszymu.app.Core;
import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.gui.LyricsZymuScreen;
import Dev.lyricszymu.media.MediaManager;
import Dev.lyricszymu.media.YouTubeOAuth;
import Dev.lyricszymu.perf.AutoPerf;
import Dev.lyricszymu.render.Chroma;
import Dev.lyricszymu.render.ExtraHud;
import Dev.lyricszymu.render.Hud;
import Dev.lyricszymu.render.LivePing;
import Dev.lyricszymu.render.WorldLyrics;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.class_1269;
import net.minecraft.class_310;

/** Starts the imported LyricsZymu systems inside Nebula's existing client lifecycle. */
public final class LyricsZymuRuntime {
    private static boolean initialized;

    private LyricsZymuRuntime() {}

    public static synchronized void initialize() {
        if (initialized) return;
        initialized = true;

        ConfigManager.load();
        YouTubeOAuth.load();
        Keys.register();
        Core.init();
        HudElementRegistry.attachElementBefore(VanillaHudElements.MISC_OVERLAYS, LyricsZymu.id("world_lyrics"), Hud::renderWorldLayer);
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, LyricsZymu.id("top_bar"), Hud::renderTopLayer);
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, LyricsZymu.id("extra_hud"), ExtraHud::render);
        ExtraHud.init();

        ClientTickEvents.END_CLIENT_TICK.register(Keys::tick);
        ClientTickEvents.END_CLIENT_TICK.register(LivePing::tick);
        ClientTickEvents.END_CLIENT_TICK.register(AutoPerf::tick);
        WorldRenderEvents.AFTER_ENTITIES.register(ctx -> {
            if (!Chroma.drawsLate() && !WorldLyrics.lateForShaders()) {
                Hud.renderWorldSky(ctx.matrices(), ctx.consumers());
                WorldLyrics.renderWorld(ctx.matrices(), ctx.consumers());
            } else {
                Chroma.deferred = true;
            }
        });
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> class_1269.field_5811);
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> MediaManager.get().start());
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> MediaManager.get().stop());
        LyricsZymu.LOG.info("LyricsZymu systems attached to Nebula lifecycle");
    }

    public static void setYouTubeClientId(String clientId) {
        YouTubeOAuth.setClientId(clientId);
    }

    public static void loginYouTube() { YouTubeOAuth.login(); }
    public static void logoutYouTube() { YouTubeOAuth.logout(); }
    public static String youtubePlaylistSummary() {
        return YouTubeOAuth.playlists().stream().limit(4).map(YouTubeOAuth.Playlist::title)
                .collect(java.util.stream.Collectors.joining(" • "));
    }
    public static void refreshYouTubePlaylists() { YouTubeOAuth.refreshPlaylists(); }
    public static void loadPublicYouTubePlaylist(String input) { YouTubeOAuth.loadPublicPlaylist(input); }
    public static String youtubeStatus() { return YouTubeOAuth.status(); }
    public static String youtubeError() { return YouTubeOAuth.error(); }
    public static String youtubeClientId() { return YouTubeOAuth.clientId(); }
    public static int youtubePlaylistCount() { return YouTubeOAuth.playlists().size(); }

    /** Opens the original Fix/LyricsZymu interface over the currently open Nebula screen. */
    public static void openScreen() {
        class_310 client = class_310.method_1551();
        if (client != null && client.field_1755 == null) return;
        if (client != null && !(client.field_1755 instanceof LyricsZymuScreen)) {
            client.method_1507(new LyricsZymuScreen(client.field_1755));
        }
    }
}
