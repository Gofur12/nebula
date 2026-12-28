package dev.nebulamusicmusic.render;

import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.streambridge.StreamBridgeManager;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_408;

/** Lapisan HUD stream 2D (chat, alert, follower, timer, request). */
public final class StreamOverlay {
   private StreamOverlay() {
   }

   public static void render(class_332 context) {
      NebulaConfig config = ConfigManager.get();
      class_310 client = class_310.method_1551();
      if (config != null && config.enabled && config.streamBridgeEnabled && StreamBridgeManager.get().isActivated()) {
         StreamHudRenderer.render2D(context, config, false, client.field_1755 instanceof class_408);
      }
   }
}
