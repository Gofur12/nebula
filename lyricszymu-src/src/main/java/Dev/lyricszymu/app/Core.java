package Dev.lyricszymu.app;

import Dev.lyricszymu.app.config.Config;
import Dev.lyricszymu.app.config.Storage;
import Dev.lyricszymu.app.cosmetic.DeathFx;
import Dev.lyricszymu.app.cosmetic.PhoneMenu;
import Dev.lyricszymu.app.hud.Gfx;
import Dev.lyricszymu.app.hud.GlassHotbar;
import Dev.lyricszymu.app.lyrics.SpotifyClient;
import Dev.lyricszymu.app.sky.SkyImage;
import Dev.lyricszymu.app.sky.SkyRenderer;
import Dev.lyricszymu.app.util.AutoPerf;
import Dev.lyricszymu.config.ConfigManager;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.class_1269;
import net.minecraft.class_1937;
import net.minecraft.class_2874;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_4597.class_4598;
import org.joml.Matrix4f;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Core {
   public static final Logger LOG = LoggerFactory.getLogger("LyricsZymu");
   private static Config config = new Config();
   private static final Matrix4f PHONE_MAT = new Matrix4f();

   private Core() {
   }

   public static Config cfg() {
      return config;
   }

   public static boolean skyWorld(class_1937 var0) {
      if (var0 == null) {
         return false;
      }

      if (var0.method_27983() == class_1937.field_25179) {
         return true;
      }

      if (var0.method_27983() != class_1937.field_25180 && var0.method_27983() != class_1937.field_25181) {
         try {
            class_2874 var1 = var0.method_8597();
            return var1.comp_642() && !var1.comp_643();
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
         SkyImage.reload();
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
      HudElementRegistry.addFirst(class_2960.method_60655("lyricszymu", "sky_flash"), SkyRenderer::render);
      HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, var0 -> (var1, var2) -> {
         if (!PhoneMenu.pointerShown()) {
            var0.render(var1, var2);
         }
      });
      HudElementRegistry.replaceElement(VanillaHudElements.HOTBAR, GlassHotbar::wrap);
      AttackEntityCallback.EVENT.register((AttackEntityCallback)(var0, var1, var2, var3, var4) -> {
         DeathFx.onAttack(var3);
         return class_1269.field_5811;
      });
      ClientTickEvents.END_CLIENT_TICK.register(Core::tick);
      ClientTickEvents.START_CLIENT_TICK.register(PhoneMenu::startTick);
   }

   public static void renderWorldPhoneMenu(class_4587 var0) {
      class_310 var1 = class_310.method_1551();
      if (var1.field_1724 != null && var0 != null) {
         class_4598 var2 = var1.method_22940().method_23000();
         float var3 = var1.method_61966().method_60637(false);

         try {
            PhoneMenu.render(var1, var2, PHONE_MAT.set(var0.method_23760().method_23761()), var3);
         } catch (Throwable var5) {
            LOG.debug("world menu draw failed", var5);
         }

         var2.method_22993();
      }
   }

   private static void tick(class_310 var0) {
      if (!ConfigManager.get().enabled) {
         PhoneMenu.tick(var0);
         DeathFx.tick(var0);
      } else {
         SpotifyClient.tick();
         AutoPerf.tick(var0);
         PhoneMenu.tick(var0);
         DeathFx.tick(var0);
         SkyRenderer.tick(var0);
      }
   }
}
