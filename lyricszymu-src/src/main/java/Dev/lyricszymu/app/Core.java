package Dev.lyricszymu.app;

import Dev.lyricszymu.app.config.Config;
import Dev.lyricszymu.app.config.Storage;
import Dev.lyricszymu.app.cosmetic.PhoneMenu;
import Dev.lyricszymu.app.hud.Gfx;
import Dev.lyricszymu.app.hud.GlassHotbar;
import Dev.lyricszymu.app.lyrics.SpotifyClient;
import Dev.lyricszymu.app.util.AutoPerf;
import Dev.lyricszymu.config.ConfigManager;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Core {
   public static final Logger LOG = LoggerFactory.getLogger("LyricsZymu");
   private static Config config = new Config();

   private Core() {
   }

   public static Config cfg() {
      return config;
   }

   public static boolean skyWorld(Level var0) {
      if (var0 == null) {
         return false;
      } else if (var0.dimension() == Level.OVERWORLD) {
         return true;
      } else if (var0.dimension() != Level.NETHER && var0.dimension() != Level.END) {
         try {
            DimensionType var1 = var0.dimensionType();
            return var1.hasSkyLight() && !var1.hasCeiling();
         } catch (Throwable var2) {
            return true;
         }
      } else {
         return false;
      }
   }

   public static void applyJson(JsonObject var0) {
      try {
         Config var1 = (Config)new Gson().fromJson(var0, Config.class);
         if (var1 == null) {
            return;
         }

         var1.clamp();
         var1.uiFont = Gfx.FONT_IDS.length;
         config = var1;
         saveConfig();
      } catch (Throwable var2) {
         LOG.warn("[LyricsZymu] Could not load the sky part of the profile", var2);
      }
   }

   public static void resetConfig() {
      Config var0 = new Config();
      var0.clamp();
      var0.uiFont = Gfx.FONT_IDS.length;
      config = var0;
      saveConfig();
   }

   public static void saveConfig() {
      config.clamp();
      Storage.save("settings.json", config);
   }

   public static void init() {
      config = Storage.load("settings.json", Config.class, Config::new);
      config.clamp();
      config.uiFont = Gfx.FONT_IDS.length;
      saveConfig();
      HudElementRegistry.replaceElement(VanillaHudElements.HOTBAR, GlassHotbar::wrap);
      ClientTickEvents.END_CLIENT_TICK.register(Core::tick);
   }

   private static void tick(Minecraft var0) {
      if (ConfigManager.get().enabled) {
         SpotifyClient.tick();
         AutoPerf.tick(var0);
      }
   }
}
