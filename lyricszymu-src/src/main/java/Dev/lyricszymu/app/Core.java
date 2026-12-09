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
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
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
      HudElementRegistry.addFirst(Identifier.fromNamespaceAndPath("lyricszymu", "sky_flash"), SkyRenderer::render);
      HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, var0 -> (var1, var2) -> {
         if (!PhoneMenu.pointerShown()) {
            var0.render(var1, var2);
         }
      });
      HudElementRegistry.replaceElement(VanillaHudElements.HOTBAR, GlassHotbar::wrap);
      AttackEntityCallback.EVENT.register((AttackEntityCallback)(var0, var1, var2, var3, var4) -> {
         DeathFx.onAttack(var3);
         return InteractionResult.PASS;
      });
      ClientTickEvents.END_CLIENT_TICK.register(Core::tick);
      ClientTickEvents.START_CLIENT_TICK.register(PhoneMenu::startTick);
   }

   public static void renderWorldPhoneMenu(PoseStack var0) {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player != null && var0 != null) {
         BufferSource var2 = var1.renderBuffers().bufferSource();
         float var3 = var1.getDeltaTracker().getGameTimeDeltaPartialTick(false);

         try {
            PhoneMenu.render(var1, var2, PHONE_MAT.set(var0.last().pose()), var3);
         } catch (Throwable var5) {
            LOG.debug("world menu draw failed", var5);
         }

         var2.endBatch();
      }
   }

   private static void tick(Minecraft var0) {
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
