package Dev.lyricszymu.config;

import Dev.lyricszymu.LyricsZymu;
import Dev.lyricszymu.app.Core;
import Dev.lyricszymu.gui.theme.ThemeRenderer;
import Dev.lyricszymu.gui.theme.UiTheme;
import Dev.lyricszymu.streambridge.ZymuKeyValidator;
import Dev.lyricszymu.streambridge.request.RequestAccessMode;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;
import net.fabricmc.loader.api.FabricLoader;

public final class ConfigManager {
   public static boolean moveKeys;
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
   private static LZConfig config = new LZConfig();
   private static final Map<String, String[]> GROUPS = new LinkedHashMap<>();
   private static final Set<String> DROP = Set.of("connection", "spotifyClientId", "spotifyRefreshToken", "streamBridgeLicenseKey", "streamBridgeLicenseHash");

   private ConfigManager() {
   }

   public static LZConfig get() {
      return config;
   }

   public static Path dir() {
      Path var0 = FabricLoader.getInstance().getConfigDir().resolve("lyricszymu");

      try {
         Files.createDirectories(var0);
      } catch (IOException var2) {
      }

      return var0;
   }

   private static Path file() {
      return dir().resolve("config.json");
   }

   private static boolean isColor(String var0) {
      return var0.endsWith("Color") && !var0.equals("twoColor") && !var0.equals("world3dNeonColor") && !var0.equals("kineticNeonColor")
         || var0.equals("customMain")
         || var0.equals("customA")
         || var0.equals("customB");
   }

   static JsonObject toPretty(LZConfig var0) {
      JsonObject var1 = GSON.toJsonTree(var0).getAsJsonObject();
      JsonObject var2 = new JsonObject();
      var2.addProperty("_info", "Lyrics Zymu - Re Glass Edition. Colors: #RRGGBB or \"auto\".");
      var2.add("configVersion", var1.remove("configVersion"));
      HashSet<String> var3 = new HashSet<>();

      for (Entry<String, String[]> var5 : GROUPS.entrySet()) {
         JsonObject var6 = new JsonObject();

         for (String var10 : (String[])var5.getValue()) {
            JsonElement var11 = var1.get(var10);
            if (var11 != null) {
               var3.add(var10);
               if (isColor(var10) && var11.isJsonPrimitive() && var11.getAsJsonPrimitive().isNumber()) {
                  int var12 = var11.getAsInt();
                  var11 = new JsonPrimitive(
                     var12 == 0 ? "auto" : (var12 >>> 24 == 255 ? String.format("#%06X", var12 & 16777215) : String.format("#%08X", var12))
                  );
               }

               var6.add(var10, (JsonElement)var11);
            }
         }

         var2.add((String)var5.getKey(), var6);
      }

      JsonObject var13 = new JsonObject();

      for (Entry var15 : var1.entrySet()) {
         if (!var3.contains(var15.getKey()) && !DROP.contains(var15.getKey()) && !((String)var15.getKey()).equals("profiles")) {
            var13.add((String)var15.getKey(), (JsonElement)var15.getValue());
         }
      }

      if (var13.size() > 0) {
         var2.add("other", var13);
      }

      var2.add("profiles", var1.get("profiles"));
      return var2;
   }

   static JsonObject flatten(JsonObject var0) {
      JsonObject var2 = new JsonObject();

      for (Entry var4 : var0.entrySet()) {
         String var1 = (String)var4.getKey();
         JsonElement var5 = (JsonElement)var4.getValue();
         if (var5.isJsonObject() && !var1.equals("profiles")) {
            for (Entry var7 : var5.getAsJsonObject().entrySet()) {
               var2.add((String)var7.getKey(), (JsonElement)var7.getValue());
            }
         } else if (!var1.startsWith("_")) {
            var2.add(var1, var5);
         }
      }

      for (Entry var12 : (List<Entry>)(List)new ArrayList(var2.entrySet())) {
         if (isColor((String)var12.getKey())
            && ((JsonElement)var12.getValue()).isJsonPrimitive()
            && ((JsonElement)var12.getValue()).getAsJsonPrimitive().isString()) {
            String var9 = ((JsonElement)var12.getValue()).getAsString().trim();
            int var13 = 0;
            if (var9.startsWith("#")) {
               try {
                  long var14 = Long.parseLong(var9.substring(1), 16);
                  var13 = var9.length() <= 7 ? (int)(4278190080L | var14) : (int)var14;
               } catch (NumberFormatException var8) {
               }
            }

            var2.addProperty((String)var12.getKey(), var13);
         }
      }

      if (var2.has("uiTheme") && var2.get("uiTheme").isJsonPrimitive() && var2.get("uiTheme").getAsJsonPrimitive().isString()) {
         String var11 = var2.get("uiTheme").getAsString().trim().replace(' ', '_');
         if ("LIQUID_GLASS".equalsIgnoreCase(var11) || "CLEAR_LIQUID_GLASS".equalsIgnoreCase(var11) || "RE_GLASS".equalsIgnoreCase(var11)) {
            var2.addProperty("uiTheme", "RE_GLASS");
         } else if ("FOX_GLASS".equalsIgnoreCase(var11) || "OZY_FOX".equalsIgnoreCase(var11) || "FOX_GLASS_(OZY)".equalsIgnoreCase(var11)) {
            var2.addProperty("uiTheme", "FOX_GLASS");
         }
      }

      return var2;
   }

   private static void ensureDefaults(LZConfig var0) {
      if (var0.uiTheme == null) {
         var0.uiTheme = UiTheme.RE_GLASS;
      }

      var0.reGlassTintHex = ThemeRenderer.normalizeHex(var0.reGlassTintHex, "#0F172A");
      var0.reGlassAlpha = Math.max(0.1F, Math.min(0.9F, !Float.isNaN(var0.reGlassAlpha) && !(var0.reGlassAlpha <= 0.0F) ? var0.reGlassAlpha : 0.55F));
      var0.reGlassAccentHex = ThemeRenderer.normalizeHex(var0.reGlassAccentHex, "#38BDF8");
      var0.reGlassAccentAlpha = Math.max(
         0.1F, Math.min(1.0F, !Float.isNaN(var0.reGlassAccentAlpha) && !(var0.reGlassAccentAlpha <= 0.0F) ? var0.reGlassAccentAlpha : 0.78F)
      );
      if (var0.world3dLayout == null) {
         var0.world3dLayout = LZConfig.WorldLyricLayout.STACKED;
      }

      if (var0.world3dColorMode == null) {
         var0.world3dColorMode = LZConfig.WorldLyricColorMode.THEME_SYNC;
      }

      if (var0.world3dNeonColor == null) {
         var0.world3dNeonColor = LZConfig.WorldLyricNeonColor.CYAN;
      }

      if (var0.world3dExitMode == null) {
         var0.world3dExitMode = LZConfig.WorldLyricExitMode.DEFAULT_FADE;
      }

      if (var0.kineticDimension == null) {
         var0.kineticDimension = LZConfig.KineticDimension.MODE_2D;
      }

      if (var0.kineticColorMode == null) {
         var0.kineticColorMode = LZConfig.KineticColorMode.PASTEL;
      }

      if (var0.kineticNeonColor == null) {
         var0.kineticNeonColor = LZConfig.WorldLyricNeonColor.CYAN;
      }

      if (var0.topBarShape == null) {
         var0.topBarShape = LZConfig.TopBarShape.ISLAND;
      }

      if (var0.codeLyricsBg == null) {
         var0.codeLyricsBg = LZConfig.CodeLyricsBgMode.AUTO;
      }

      if (var0.streamYoutubeTarget == null) {
         var0.streamYoutubeTarget = "";
      }

      if (var0.streamTiktokLocalUrl == null || var0.streamTiktokLocalUrl.isBlank()) {
         var0.streamTiktokLocalUrl = "ws://localhost:21213";
      }

      if (var0.streamTiktokSignKey == null) {
         var0.streamTiktokSignKey = "";
      }

      if (var0.streamTiktokUsername == null) {
         var0.streamTiktokUsername = "";
      }

      if (var0.streamTiktokTarget == null) {
         var0.streamTiktokTarget = "";
      }

      if (var0.streamTiktokUsername.isEmpty() && !var0.streamTiktokTarget.isEmpty()) {
         String var1 = var0.streamTiktokTarget.trim();
         if (!var1.startsWith("ws://") && !var1.startsWith("wss://") && !var1.startsWith("http://")) {
            var0.streamTiktokUsername = var1;
         }
      }

      if (var0.streamSaweriaPort < 1024 || var0.streamSaweriaPort > 65535) {
         var0.streamSaweriaPort = 21214;
      }

      if (var0.sociaBuzzOverlayUrl == null) {
         var0.sociaBuzzOverlayUrl = "";
      }

      if (var0.streamBanwords == null) {
         var0.streamBanwords = new ArrayList<>();
      }

      if (var0.streamBlockedUsers == null) {
         var0.streamBlockedUsers = new ArrayList<>();
      }

      if (var0.songOffsets == null) {
         var0.songOffsets = new HashMap<>();
      }

      if (var0.requestBlacklist == null) {
         var0.requestBlacklist = new ArrayList<>();
      } else {
         ArrayList var8 = new ArrayList(var0.requestBlacklist.size());

         for (String var3 : var0.requestBlacklist) {
            if (var3 != null) {
               String var4 = var3.trim().replaceAll("\\s+", " ");
               if (!var4.isEmpty()) {
                  boolean var5 = false;

                  for (String var7 : (List<String>)(List)var8) {
                     if (var7.equalsIgnoreCase(var4)) {
                        var5 = true;
                        break;
                     }
                  }

                  if (!var5) {
                     var8.add(var4);
                  }
               }
            }
         }

         var0.requestBlacklist = var8;
      }

      if (var0.zymuKey == null) {
         var0.zymuKey = "";
      } else {
         var0.zymuKey = ZymuKeyValidator.normalizeKeyInput(var0.zymuKey);
      }

      var0.streamBridgeLicenseKey = "";
      var0.streamBridgeLicenseHash = "";
      var0.streamBridgeActivated = ZymuKeyValidator.validate(var0.streamTiktokUsername, var0.zymuKey);
      if (var0.streamRequestMaxQueue < 1 || var0.streamRequestMaxQueue > 50) {
         var0.streamRequestMaxQueue = 10;
      }

      if (var0.streamRequestMaxPerUser < 1 || var0.streamRequestMaxPerUser > 5) {
         var0.streamRequestMaxPerUser = 2;
      }

      if (var0.streamRequestUserCooldownSec < 0) {
         var0.streamRequestUserCooldownSec = 900;
      }

      if (var0.streamRequestGlobalCooldownSec < 0) {
         var0.streamRequestGlobalCooldownSec = 15;
      }

      if (var0.streamRequestAccess == null) {
         var0.streamRequestAccess = RequestAccessMode.ALL;
      }

      if (var0.streamRequestSourcePriority == null || var0.streamRequestSourcePriority.isBlank()) {
         var0.streamRequestSourcePriority = "YTMUSIC";
      }

      if (var0.streamChatDurationSec < 15 || var0.streamChatDurationSec > 180) {
         var0.streamChatDurationSec = 90;
      }

      if (var0.streamCustomNotifSound == null) {
         var0.streamCustomNotifSound = "";
      }

      if (Float.isNaN(var0.streamNotifSoundVolume) || var0.streamNotifSoundVolume < 0.0F) {
         var0.streamNotifSoundVolume = 0.85F;
      } else if (var0.streamNotifSoundVolume > 1.0F) {
         var0.streamNotifSoundVolume = 1.0F;
      }

      var0.streamHudOpacity = Math.max(0.25F, Math.min(1.0F, var0.streamHudOpacity <= 0.0F ? 0.92F : var0.streamHudOpacity));
      var0.streamChatScale = Math.max(0.5F, Math.min(2.0F, var0.streamChatScale <= 0.0F ? 1.0F : var0.streamChatScale));
      var0.streamAlertScale = Math.max(0.5F, Math.min(2.0F, var0.streamAlertScale <= 0.0F ? 1.0F : var0.streamAlertScale));
      var0.streamRequesterScale = Math.max(0.5F, Math.min(2.0F, var0.streamRequesterScale <= 0.0F ? 1.0F : var0.streamRequesterScale));
      var0.extraHudScale = Math.max(0.5F, Math.min(2.0F, !Float.isNaN(var0.extraHudScale) && !(var0.extraHudScale <= 0.0F) ? var0.extraHudScale : 1.0F));
      if (var0.lzBadgeCorner == null) {
         var0.lzBadgeCorner = LZConfig.LzBadgeCorner.TOP_LEFT;
      }

      if (var0.streamUiFrame == null) {
         var0.streamUiFrame = LZConfig.UiFrameTheme.DEFAULT;
      }

      if (var0.extraHubUiFrame == null) {
         var0.extraHubUiFrame = LZConfig.UiFrameTheme.DEFAULT;
      }
   }

   public static void load() {
      Path var0 = file();
      if (Files.exists(var0)) {
         try {
            JsonObject var1 = flatten(JsonParser.parseString(Files.readString(var0, StandardCharsets.UTF_8)).getAsJsonObject());
            LZConfig var2 = (LZConfig)GSON.fromJson(var1, LZConfig.class);
            if (var2 != null) {
               if (var2.profiles == null) {
                  var2.profiles = new LinkedHashMap<>();
               }

               if (var2.source == null || var2.source == LZConfig.Source.ANY || var2.source == LZConfig.Source.SOUNDCLOUD) {
                  var2.source = LZConfig.Source.SPOTIFY;
               }

               int var3 = var1.has("configVersion") ? var1.get("configVersion").getAsInt() : 1;
               if (var3 < 4) {
                  var2.lyricsStyle = LZConfig.LyricsStyle.FLOATING;
               }

               if (var3 < 5) {
                  var2.soundStyle = 0;
               }

               if (!var1.has("skyPreset")) {
                  var2.skyPreset = "watercolor";
               }

               if ("candy".equals(var2.skyPreset)) {
                  var2.skyPreset = "lilac";
               }

               if (!var1.has("stars")) {
                  var2.stars = true;
               }

               if (!var1.has("motes")) {
                  var2.motes = true;
               }

               if (!var1.has("streaks")) {
                  var2.streaks = true;
               }

               if (var3 < 6) {
                  var2.songChime = false;
               }

               if (var3 < 7) {
                  moveKeys = true;
               }

               if (var3 < 8) {
                  var2.stars = true;
                  var2.streaks = true;
               }

               if (var3 < 9) {
                  var2.beatGlow = false;
               }

               if (var3 < 11) {
                  float var5 = var2.twoColorStrength = var2.twoColor ? 0.6F : 0.0F;
               }

               if (var3 < 10) {
                  var2.customHotbar = false;
               }

               var2.viewLock = false;
               if (var3 < 13) {
                  var2.customWeather = 0;
               }

               if (var3 < 12) {
                  var2.followView = false;
               }

               var2.randomPosition = true;
               if (var3 < 14) {
                  var2.syncOffsetMs = 0;
               }

               if (var2.lyricsStyle == LZConfig.LyricsStyle.SCREEN || var2.lyricsStyle == LZConfig.LyricsStyle.WALL || var2.lyricsStyle == null) {
                  var2.lyricsStyle = LZConfig.LyricsStyle.FLOATING;
               }

               if (var3 < 15) {
                  var2.font = "poppins";
               }

               if (var3 < 16) {
                  var2.theme = "lavender";
                  var2.customTheme = false;
                  var2.accentColor = 0;
                  var2.barColor = 0;
               }

               if (var3 < 17) {
                  var2.allCaps = true;
                  var2.twoColorStrength = 0.0F;
               }

               if (var3 < 18) {
                  var2.font = "poppins";
                  var2.enterAnim = LZConfig.EnterAnim.NEON;
               }

               if (var3 < 19) {
                  var2.enterAnim = LZConfig.EnterAnim.WORD;
                  var2.twoColorStrength = 0.6F;
               }

               if (var3 < 20) {
                  if (Set.of("allura", "parisienne", "alexbrush", "sacramento", "greatvibes", "dancing").contains(var2.font)) {
                     var2.font = "poppins";
                  }

                  var2.showLyrics = true;
               }

               if (var3 < 21 && "poppins".equals(var2.font)) {
                  var2.font = "righteous";
               }

               if (var2.uiTheme == null) {
                  var2.uiTheme = UiTheme.RE_GLASS;
               }

               if (var3 < 24) {
                  if (!var1.has("reGlassTintHex")) {
                     var2.reGlassTintHex = "#0F172A";
                  }

                  if (!var1.has("reGlassAlpha")) {
                     var2.reGlassAlpha = 0.55F;
                  }

                  if (!var1.has("reGlassAccentHex")) {
                     var2.reGlassAccentHex = "#38BDF8";
                  }

                  if (!var1.has("reGlassAccentAlpha")) {
                     var2.reGlassAccentAlpha = 0.78F;
                  }

                  if (!var1.has("reGlassSyncAccent")) {
                     var2.reGlassSyncAccent = true;
                  }
               }

               if (!var1.has("enableGlobalVanillaTheme")) {
                  var2.enableGlobalVanillaTheme = true;
               }

               if (var3 < 23) {
                  var2.showTopBar = true;
                  var2.showTopbarIsland = true;
                  var2.showOnlyWhenPlaying = false;
               }

               if (!var1.has("streamRequestEnabled")) {
                  var2.streamRequestEnabled = true;
               }

               if (!var1.has("streamRequestAutoPlay")) {
                  var2.streamRequestAutoPlay = true;
               }

               if (!var1.has("streamJoinNotify")) {
                  var2.streamJoinNotify = true;
               }

               if (!var1.has("streamQuickToggleButton")) {
                  var2.streamQuickToggleButton = true;
               }

               if (!var1.has("streamNotifSoundEnabled")) {
                  var2.streamNotifSoundEnabled = true;
               }

               if (!var1.has("streamNotifSoundVolume")) {
                  var2.streamNotifSoundVolume = 0.85F;
               }

               if (!var1.has("extraHudEnabled")) {
                  var2.extraHudEnabled = true;
               }

               if (!var1.has("extraHudCoordsEnabled")) {
                  var2.extraHudCoordsEnabled = true;
               }

               if (!var1.has("extraHudHeldItemEnabled")) {
                  var2.extraHudHeldItemEnabled = true;
               }

               if (!var1.has("extraHudPlayerStatusEnabled")) {
                  var2.extraHudPlayerStatusEnabled = true;
               }

               if (!var1.has("extraHudPlayerAvatarEnabled")) {
                  var2.extraHudPlayerAvatarEnabled = true;
               }

               if (!var1.has("extraHudXpBarEnabled")) {
                  var2.extraHudXpBarEnabled = true;
               }

               if (!var1.has("extraHudHideVanillaStatus")) {
                  var2.extraHudHideVanillaStatus = false;
               }

               if (!var1.has("extraHudArmorEnabled")) {
                  var2.extraHudArmorEnabled = true;
               }

               if (!var1.has("extraHudX")) {
                  var2.extraHudX = -1.0F;
               }

               if (!var1.has("extraHudY")) {
                  var2.extraHudY = -1.0F;
               }

               if (!var1.has("extraHudStatusX")) {
                  var2.extraHudStatusX = -1.0F;
               }

               if (!var1.has("extraHudStatusY")) {
                  var2.extraHudStatusY = -1.0F;
               }

               if (!var1.has("extraHudArmorX")) {
                  var2.extraHudArmorX = -1.0F;
               }

               if (!var1.has("extraHudArmorY")) {
                  var2.extraHudArmorY = -1.0F;
               }

               if (!var1.has("extraHudScale")) {
                  var2.extraHudScale = 1.0F;
               }

               if (!var1.has("lzCornerBadge")) {
                  var2.lzCornerBadge = true;
               }

               if (!var1.has("zymuHubMorphAnim")) {
                  var2.zymuHubMorphAnim = true;
               }

               if (!var1.has("lzBadgeX")) {
                  var2.lzBadgeX = -1.0F;
               }

               if (!var1.has("lzBadgeY")) {
                  var2.lzBadgeY = -1.0F;
               }

               if (!var1.has("streamUiFrame") || var2.streamUiFrame == null) {
                  var2.streamUiFrame = LZConfig.UiFrameTheme.DEFAULT;
               }

               if (!var1.has("extraHubUiFrame") || var2.extraHubUiFrame == null) {
                  var2.extraHubUiFrame = LZConfig.UiFrameTheme.DEFAULT;
               }

               ensureDefaults(var2);
               var2.configVersion = 24;
               config = var2;
            }
         } catch (Exception var6) {
            LyricsZymu.LOG.warn("Could not read config, using defaults", var6);
         }
      }

      save();
      ThemeRenderer.syncReGlassCache();
   }

   public static void save() {
      String var0 = GSON.toJson(toPretty(config));

      try {
         Path var1 = file().resolveSibling("config.json.tmp");
         Files.writeString(var1, var0, StandardCharsets.UTF_8);
         Files.move(var1, file(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
      } catch (Exception var4) {
         try {
            Files.writeString(file(), var0, StandardCharsets.UTF_8);
         } catch (IOException var3) {
         }
      }
   }

   public static String snapshot() {
      JsonObject var0 = GSON.toJsonTree(config).getAsJsonObject();
      var0.remove("profiles");

      for (String var2 : DROP) {
         var0.remove(var2);
      }

      try {
         var0.add("_sky", new Gson().toJsonTree(Core.cfg()));
      } catch (Throwable var3) {
      }

      return new Gson().toJson(var0);
   }

   public static String exportCode(String var0) {
      return "LZ1:" + Base64.getEncoder().encodeToString(deflate(var0.getBytes(StandardCharsets.UTF_8)));
   }

   public static String importCode(String var0) {
      if (var0 == null) {
         return null;
      } else {
         var0 = var0.trim();

         try {
            String var1;
            if (var0.startsWith("LZ1:")) {
               var1 = new String(inflate(Base64.getDecoder().decode(var0.substring(4).replaceAll("\\s", ""))), StandardCharsets.UTF_8);
            } else {
               if (!var0.startsWith("{")) {
                  return null;
               }

               var1 = var0;
            }

            JsonObject var2 = flatten(JsonParser.parseString(var1).getAsJsonObject());
            var2.remove("profiles");
            GSON.fromJson(var2, LZConfig.class);
            return new Gson().toJson(var2);
         } catch (Exception var3) {
            return null;
         }
      }
   }

   private static byte[] deflate(byte[] var0) {
      Deflater var1 = new Deflater(9);
      var1.setInput(var0);
      var1.finish();
      ByteArrayOutputStream var2 = new ByteArrayOutputStream();
      byte[] var3 = new byte[1024];

      while (!var1.finished()) {
         var2.write(var3, 0, var1.deflate(var3));
      }

      var1.end();
      return var2.toByteArray();
   }

   private static byte[] inflate(byte[] var0) throws DataFormatException {
      Inflater var2 = new Inflater();
      var2.setInput(var0);
      ByteArrayOutputStream var3 = new ByteArrayOutputStream();
      byte[] var4 = new byte[1024];

      int var1;
      while (!var2.finished() && ((var1 = var2.inflate(var4)) != 0 || !var2.needsInput() && !var2.needsDictionary())) {
         var3.write(var4, 0, var1);
      }

      var2.end();
      return var3.toByteArray();
   }

   public static void applySnapshot(String var0) {
      try {
         JsonObject var1 = JsonParser.parseString(var0).getAsJsonObject();
         JsonElement var2 = var1.remove("_sky");
         if (var2 != null && var2.isJsonObject()) {
            Core.applyJson(var2.getAsJsonObject());
         }

         LZConfig var3 = (LZConfig)GSON.fromJson(flatten(var1), LZConfig.class);
         var3.profiles = config.profiles;
         ensureDefaults(var3);
         var3.configVersion = 24;
         config = var3;
         save();
         ThemeRenderer.syncReGlassCache();
      } catch (Exception var4) {
         LyricsZymu.LOG.warn("Could not apply profile", var4);
      }
   }

   public static void reset() {
      config = new LZConfig();
      save();
      ThemeRenderer.syncReGlassCache();
   }

   public static Gson gson() {
      return GSON;
   }

   static {
      GROUPS.put(
         "general",
         new String[]{
            "enabled",
            "uiTheme",
            "enableGlobalVanillaTheme",
            "codeLyricsBg",
            "foxTailVisualizer",
            "uiSounds",
            "uiVolume",
            "soundStyle",
            "songChime",
            "mediaKeys",
            "hideInScreenshots",
            "lzCornerBadge",
            "lzBadgeCorner",
            "zymuHubMorphAnim"
         }
      );
      GROUPS.put("reGlass", new String[]{"reGlassTintHex", "reGlassAlpha", "reGlassAccentHex", "reGlassAccentAlpha", "reGlassSyncAccent"});
      GROUPS.put("music", new String[]{"source", "syncOffsetMs", "lyricOffsetMs", "songOffsets"});
      GROUPS.put(
         "lyrics",
         new String[]{
            "lyricsOn",
            "showLyrics",
            "lyricsStyle",
            "world3dFollowCamera",
            "world3dLayout",
            "world3dColorMode",
            "world3dNeonColor",
            "world3dExitMode",
            "world3dFoxWisps",
            "kineticDimension",
            "kineticColorMode",
            "kineticNeonColor",
            "sparkleDriftThemeAccent",
            "sentenceMode",
            "allCaps",
            "floatHeight",
            "skyWords",
            "randomPosition",
            "followView",
            "viewLock",
            "showUnderground",
            "musicNotes",
            "lyricsScale",
            "lyricsDistance",
            "skyDistance",
            "textShadow",
            "shadowColor",
            "textOpacity",
            "maxLines",
            "varySizes",
            "arcLayout",
            "enterAnim",
            "exitAnim",
            "animSpeed"
         }
      );
      GROUPS.put(
         "style",
         new String[]{
            "font",
            "textStyle",
            "theme",
            "customTheme",
            "singleColor",
            "customMain",
            "customA",
            "customB",
            "twoColor",
            "twoColorStrength",
            "twoColorColor",
            "glow",
            "beatGlow",
            "accentColor"
         }
      );
      GROUPS.put(
         "sky",
         new String[]{
            "skyPreset",
            "skyColor",
            "plainSkyColor",
            "skyAlways",
            "chroma",
            "chromaColor",
            "stars",
            "starDensity",
            "starColor",
            "motes",
            "moteDensity",
            "moteColor",
            "streaks",
            "streakDensity",
            "streakColor",
            "customTop",
            "customHorizon",
            "customAurora1",
            "customAurora2",
            "customAurora",
            "customStars",
            "customMoon",
            "customShooting",
            "customWeather",
            "weatherRain",
            "weatherSnow",
            "weatherEmbers"
         }
      );
      GROUPS.put(
         "topBar",
         new String[]{
            "showTopBar",
            "showTopbarIsland",
            "topBarShape",
            "customHotbar",
            "hotbarColor",
            "hotbarBarColor",
            "topBarStyle",
            "topBarFont",
            "topBarScale",
            "barColor",
            "clock",
            "ping",
            "fps",
            "showOnlyWhenPlaying",
            "hideWhenStopped",
            "dimWhenIdle"
         }
      );
      GROUPS.put(
         "performance",
         new String[]{
            "autoPerf", "ultraPerf", "targetFps", "quality", "profile", "fpsBoost", "boostBefore", "fxSkyColor", "fxWeather", "fxAurora", "fxStars", "lastSky"
         }
      );
      GROUPS.put("positions", new String[]{"topBarX", "topBarY", "screenLyricsX", "screenLyricsY"});
      GROUPS.put(
         "streamBridge",
         new String[]{
            "streamBridgeEnabled",
            "streamYoutubeTarget",
            "streamTiktokTarget",
            "streamTiktokLocalMode",
            "streamTiktokUsername",
            "streamTiktokLocalUrl",
            "streamTiktokSignKey",
            "streamSaweriaEnabled",
            "streamSaweriaPort",
            "streamSaweriaKey",
            "sociaBuzzOverlayUrl",
            "streamFilterBlockWholeMessage",
            "streamBanwords",
            "streamBlockedUsers",
            "requestBlacklist",
            "streamBridgeActivated",
            "zymuKey",
            "streamRequestEnabled",
            "streamRequestAutoPlay",
            "streamRequestMaxQueue",
            "streamRequestMaxPerUser",
            "streamRequestUserCooldownSec",
            "streamRequestGlobalCooldownSec",
            "streamRequestAccess",
            "streamRequestSourcePriority",
            "streamChatHud",
            "streamChat3dMode",
            "streamChatUiStyle",
            "streamUiFrame",
            "streamAlertBanner",
            "streamRequesterBadge",
            "streamJoinNotify",
            "streamChatDurationSec",
            "streamNotifSoundEnabled",
            "streamNotifSoundVolume",
            "streamCustomNotifSound",
            "streamQuickToggleButton",
            "streamHudOpacity",
            "streamChatX",
            "streamChatY",
            "streamChatScale",
            "streamAlertX",
            "streamAlertY",
            "streamAlertScale",
            "streamRequesterX",
            "streamRequesterY",
            "streamRequesterScale"
         }
      );
      GROUPS.put(
         "extraHud",
         new String[]{
            "extraHudEnabled",
            "extraHudCoordsEnabled",
            "extraHudHeldItemEnabled",
            "extraHudPlayerStatusEnabled",
            "extraHudPlayerAvatarEnabled",
            "extraHudXpBarEnabled",
            "extraHudHideVanillaStatus",
            "extraHudArmorEnabled",
            "extraHudUiFrame",
            "extraHudX",
            "extraHudY",
            "extraHudStatusX",
            "extraHudStatusY",
            "extraHudArmorX",
            "extraHudArmorY",
            "extraHudScale",
            "lzBadgeX",
            "lzBadgeY"
         }
      );
   }
}
