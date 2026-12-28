package dev.nebulamusicmusic;

import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.media.MediaManager;
import dev.nebulamusicmusic.media.NativeAudioPlayer;
import dev.nebulamusicmusic.media.android.Platform;
import dev.nebulamusicmusic.media.lyscraft.Settings;
import dev.nebulamusicmusic.media.lyscraft.YtDlp;
import dev.nebulamusicmusic.render.ExtraHud;
import dev.nebulamusicmusic.render.Hud;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.ClientStarted;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.ClientStopping;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.class_310;

public class NebulaClient implements ClientModInitializer {
   public void onInitializeClient() {
      ConfigManager.load();
      Keys.register();
      ExtraHud.init();
      HudRenderCallback.EVENT.register((HudRenderCallback)(var0, var1) -> {
         class_310 var2 = class_310.method_1551();
         if (var2 != null && var2.field_1724 != null && var2.field_1687 != null) {
            if (var2.field_1690 == null || !var2.field_1690.field_1842) {
               Hud.renderWorldLayer(var0, var1);
               Hud.renderTopLayer(var0, var1);
               ExtraHud.render(var0, var1);
               dev.nebulamusicmusic.render.StreamOverlay.render(var0);
            }
         }
      });
      ClientTickEvents.END_CLIENT_TICK.register(Keys::tick);
      ClientTickEvents.END_CLIENT_TICK.register(dev.nebulamusicmusic.com.soundify.audio.SoundifyEvents::tick);
      ClientTickEvents.END_CLIENT_TICK.register(dev.nebulamusicmusic.com.soundify.audio.SoundifyMovement::tick);
      ClientTickEvents.END_CLIENT_TICK.register(dev.nebulamusicmusic.com.soundify.audio.SoundifyHeldItem::tick);
      ClientTickEvents.END_CLIENT_TICK.register(client -> {
         dev.nebulamusicmusic.render.ChatBubble3dInteraction.tick(client);
         dev.nebulamusicmusic.streambridge.StreamBridgeManager.get().requests().tickPlaybackSync();
         dev.nebulamusicmusic.streambridge.LiveTimerManager.get().tick();
      });
      ClientLifecycleEvents.CLIENT_STARTED.register(client -> dev.nebulamusicmusic.streambridge.StreamBridgeManager.get().syncFromConfig());
      ClientLifecycleEvents.CLIENT_STOPPING.register(client -> dev.nebulamusicmusic.streambridge.StreamBridgeManager.get().shutdown());
      ClientLifecycleEvents.CLIENT_STARTED.register((ClientStarted)var0 -> {
         MediaManager.get().start();
         if (!Platform.useJavaEngine()) {
            YtDlp.prefetchFfmpegAsync();
            if (Settings.get().autoUpdateYtDlp) {
               YtDlp.updateAsync();
            }
         }
      });
      ClientLifecycleEvents.CLIENT_STOPPING.register((ClientStopping)var0 -> {
         NativeAudioPlayer.get().stop();
         MediaManager.get().stop();
      });
      Nebula.LOG.info("Nebula {} ready", "v1.6");
   }
}
