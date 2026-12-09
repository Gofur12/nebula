package Dev.lyricszymu;

import Dev.lyricszymu.app.cosmetic.PhoneMenu;
import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.config.LZConfig;
import Dev.lyricszymu.gui.DynamicNotchStreamScreen;
import Dev.lyricszymu.gui.PlayerScreen;
import Dev.lyricszymu.gui.UiSounds;
import Dev.lyricszymu.media.MediaManager;
import Dev.lyricszymu.media.Track;
import Dev.lyricszymu.render.StreamHudRenderer;
import Dev.lyricszymu.render.WorldLyrics;
import com.mojang.blaze3d.platform.InputConstants.Type;
import java.util.Locale;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping.Category;
import net.minecraft.network.chat.Component;

public final class Keys {
   public static final Category CATEGORY = Category.register(LyricsZymu.id("main"));
   public static KeyMapping openMenu;
   public static KeyMapping playPause;
   public static KeyMapping next;
   public static KeyMapping previous;
   public static KeyMapping openPlayer;
   public static KeyMapping toggle;
   public static KeyMapping lyricsEarlier;
   public static KeyMapping lyricsLater;
   public static KeyMapping toggleStreamOverlay;
   private static boolean movedKeys;

   private Keys() {
   }

   public static void register() {
      openMenu = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.lyricszymu.menu", Type.KEYSYM, 75, CATEGORY));
      playPause = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.lyricszymu.play_pause", Type.KEYSYM, 264, CATEGORY));
      next = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.lyricszymu.next", Type.KEYSYM, 262, CATEGORY));
      openPlayer = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.lyricszymu.player", Type.KEYSYM, 74, CATEGORY));
      toggle = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.lyricszymu.onoff", Type.KEYSYM, 79, CATEGORY));
      previous = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.lyricszymu.previous", Type.KEYSYM, 263, CATEGORY));
      lyricsEarlier = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.lyricszymu.earlier", Type.KEYSYM, 93, CATEGORY));
      lyricsLater = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.lyricszymu.later", Type.KEYSYM, 91, CATEGORY));
      toggleStreamOverlay = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.lyricszymu.stream_toggle", Type.KEYSYM, 89, CATEGORY));
   }

   private static void moveOldKeys(Minecraft var0) {
      movedKeys = true;
      if (ConfigManager.moveKeys && var0.options != null) {
         ConfigManager.moveKeys = false;
         boolean var1 = false;
         var1 |= move(openMenu, "key.keyboard.period");
         var1 |= move(openPlayer, "key.keyboard.semicolon");
         if (var1 | move(toggle, "key.keyboard.right.bracket")) {
            KeyMapping.resetMapping();
            var0.options.save();
         }

         ConfigManager.save();
      }
   }

   private static boolean move(KeyMapping var0, String var1) {
      if (!var1.equals(var0.saveString())) {
         return false;
      } else {
         var0.setKey(var0.getDefaultKey());
         return true;
      }
   }

   public static void tick(Minecraft var0) {
      if (!movedKeys) {
         moveOldKeys(var0);
      }

      while (openMenu.consumeClick()) {
         if (var0.screen == null) {
            PhoneMenu.open(var0);
         }
      }

      while (openPlayer.consumeClick()) {
         if (var0.screen == null) {
            var0.setScreen(new PlayerScreen());
         }
      }

      while (toggle.consumeClick()) {
         LZConfig var1 = ConfigManager.get();
         var1.enabled = !var1.enabled;
         ConfigManager.save();
         if (!var1.enabled) {
            WorldLyrics.clear();
         }

         var0.gui
            .setOverlayMessage(
               Component.literal("Lyrics Zymu: ")
                  .append(
                     Component.translatable(var1.enabled ? "lyricszymu.toggle.on" : "lyricszymu.toggle.off")
                        .withStyle(var1.enabled ? ChatFormatting.GREEN : ChatFormatting.RED)
                  ),
               false
            );
         UiSounds.play(var1.enabled ? UiSounds.TOGGLE_ON : UiSounds.TOGGLE_OFF, 1.0F);
      }

      while (lyricsEarlier.consumeClick()) {
         nudge(var0, 100);
      }

      while (lyricsLater.consumeClick()) {
         nudge(var0, -100);
      }

      boolean var3 = ConfigManager.get().mediaKeys;

      while (playPause.consumeClick()) {
         if (var3) {
            MediaManager.get().playPause();
         }
      }

      while (next.consumeClick()) {
         if (var3) {
            MediaManager.get().next();
         }
      }

      while (previous.consumeClick()) {
         if (var3) {
            MediaManager.get().previous();
         }
      }

      if (toggleStreamOverlay != null) {
         while (toggleStreamOverlay.consumeClick()) {
            if (var0.level != null && var0.screen == null) {
               var0.setScreen(new DynamicNotchStreamScreen());
            } else {
               LZConfig var2 = ConfigManager.get();
               var2.streamBridgeEnabled = !var2.streamBridgeEnabled;
               ConfigManager.save();
               if (!var2.streamBridgeEnabled) {
                  StreamHudRenderer.clearAll();
               }

               if (var0.gui != null) {
                  var0.gui
                     .setOverlayMessage(
                        Component.literal("Stream HUD: ")
                           .append(
                              Component.translatable(var2.streamBridgeEnabled ? "lyricszymu.toast.stream_on" : "lyricszymu.toast.stream_off")
                                 .withStyle(var2.streamBridgeEnabled ? ChatFormatting.GREEN : ChatFormatting.RED)
                           ),
                        false
                     );
               }

               UiSounds.play(var2.streamBridgeEnabled ? UiSounds.TOGGLE_ON : UiSounds.TOGGLE_OFF, 1.0F);
            }
         }
      }
   }

   public static KeyMapping[] all() {
      return new KeyMapping[]{openMenu, openPlayer, toggle, playPause, next, previous, toggleStreamOverlay};
   }

   private static void nudge(Minecraft var0, int var1) {
      Track var2 = MediaManager.get().track();
      if (var2 != null) {
         int var3 = MediaManager.get().adjustSongLyricOffsetMs(var1);
         String var4 = var3 == 0 ? "0 s" : (var3 > 0 ? "+" : "") + String.format(Locale.ROOT, "%.1f s", var3 / 1000.0);
         var0.gui
            .setOverlayMessage(Component.literal("Lyrics Zymu: ").append(Component.translatable("lyricszymu.toast.song_offset", new Object[]{var4})), false);
         UiSounds.play(UiSounds.CLICK, var1 > 0 ? 1.15F : 0.9F);
      }
   }
}
