package Dev.lyricszymu;

import Dev.lyricszymu.app.Core;
import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.media.MediaManager;
import Dev.lyricszymu.perf.AutoPerf;
import Dev.lyricszymu.render.Chroma;
import Dev.lyricszymu.render.ExtraHud;
import Dev.lyricszymu.render.Hud;
import Dev.lyricszymu.render.LivePing;
import Dev.lyricszymu.render.WorldLyrics;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.ClientStarted;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.ClientStopping;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.AfterEntities;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.class_1269;

public class LyricsZymuClient implements ClientModInitializer {
   public void onInitializeClient() {
      ConfigManager.load();
      Keys.register();
      Core.init();
      HudElementRegistry.attachElementBefore(VanillaHudElements.MISC_OVERLAYS, LyricsZymu.id("world_lyrics"), Hud::renderWorldLayer);
      HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, LyricsZymu.id("top_bar"), Hud::renderTopLayer);
      HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, LyricsZymu.id("extra_hud"), ExtraHud::render);
      ExtraHud.init();
      ClientTickEvents.END_CLIENT_TICK.register(Keys::tick);
      ClientTickEvents.END_CLIENT_TICK.register(LivePing::tick);
      ClientTickEvents.END_CLIENT_TICK.register(AutoPerf::tick);
      WorldRenderEvents.AFTER_ENTITIES.register((AfterEntities)ctx -> {
         if (!Chroma.drawsLate() && !WorldLyrics.lateForShaders()) {
            Hud.renderWorldSky(ctx.matrices(), ctx.consumers());
            WorldLyrics.renderWorld(ctx.matrices(), ctx.consumers());
         } else {
            Chroma.deferred = true;
         }
      });
      AttackEntityCallback.EVENT.register((AttackEntityCallback)(player, level, hand, entity, hit) -> class_1269.field_5811);
      ClientLifecycleEvents.CLIENT_STARTED.register((ClientStarted)client -> MediaManager.get().start());
      ClientLifecycleEvents.CLIENT_STOPPING.register((ClientStopping)client -> MediaManager.get().stop());
      LyricsZymu.LOG.info("Nebula {} ready", "v2.2-beta");
   }
}
