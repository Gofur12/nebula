package Dev.lyricszymu;

import Dev.lyricszymu.app.Core;
import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.gui.ZymuMenuRenderer;
import Dev.lyricszymu.media.CosmeticSync;
import Dev.lyricszymu.media.MediaManager;
import Dev.lyricszymu.perf.AutoPerf;
import Dev.lyricszymu.render.CosmeticLayer;
import Dev.lyricszymu.render.ExtraHud;
import Dev.lyricszymu.render.HelmetLayer;
import Dev.lyricszymu.render.Hud;
import Dev.lyricszymu.render.LivePing;
import Dev.lyricszymu.streambridge.StreamBridgeManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.ClientStarted;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.ClientStopping;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback.RegistrationHelper;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.world.InteractionResult;

public class LyricsZymuClient implements ClientModInitializer {
   public void onInitializeClient() {
      ConfigManager.load();
      Keys.register();
      Core.init();
      ExtraHud.init();
      ZymuMenuRenderer.init();
      HudRenderCallback.EVENT.register((HudRenderCallback)(var0, var1) -> {
         Minecraft var2 = Minecraft.getInstance();
         if (var2 != null && var2.player != null && var2.level != null) {
            if (var2.options == null || !var2.options.hideGui) {
               Hud.renderWorldLayer(var0, var1);
               Hud.renderTopLayer(var0, var1);
               ExtraHud.render(var0, var1);
            }
         }
      });
      ClientTickEvents.END_CLIENT_TICK.register(Keys::tick);
      ClientTickEvents.END_CLIENT_TICK.register(LivePing::tick);
      ClientTickEvents.END_CLIENT_TICK.register(CosmeticSync::tick);
      ClientTickEvents.END_CLIENT_TICK.register(AutoPerf::tick);
      ClientTickEvents.END_CLIENT_TICK.register((EndTick)var0 -> StreamBridgeManager.get().requests().tickPlaybackSync());
      LivingEntityFeatureRendererRegistrationCallback.EVENT.register((LivingEntityFeatureRendererRegistrationCallback)(var0, var1, var2, var3) -> {
         if (var1 instanceof AvatarRenderer var4) {
            registerLayers(var2, var4);
         }
      });
      AttackEntityCallback.EVENT.register((AttackEntityCallback)(var0, var1, var2, var3, var4) -> InteractionResult.PASS);
      ClientLifecycleEvents.CLIENT_STARTED.register((ClientStarted)var0 -> {
         MediaManager.get().start();
         StreamBridgeManager.get().syncFromConfig();
      });
      ClientLifecycleEvents.CLIENT_STOPPING.register((ClientStopping)var0 -> {
         MediaManager.get().stop();
         StreamBridgeManager.get().shutdown();
      });
      LyricsZymu.LOG.info("LyricsZymu {} ready", "v1.5");
   }

   private static void registerLayers(RegistrationHelper var0, AvatarRenderer<?> var1) {
      var0.register(new HelmetLayer(var1));
      var0.register(new CosmeticLayer(var1));
   }
}
