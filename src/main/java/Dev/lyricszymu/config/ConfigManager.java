package Dev.lyricszymu.config;

import Dev.lyricszymu.LyricsZymu;
import Dev.lyricszymu.app.Core;
import Dev.lyricszymu.gui.theme.UiTheme;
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
import java.util.HashSet;
import java.util.LinkedHashMap;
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
   private static final Set<String> DROP = Set.of("connection", "spotifyClientId", "spotifyRefreshToken");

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
      var2.addProperty("_info", "Lyrics Zymu v1.2-zymu - Futuristic Slate & Gold Edition. Colors: #RRGGBB or \"auto\".");
      var2.add("configVersion", var1.remove("configVersion"));
      HashSet var3 = new HashSet();

      for (Entry var5 : GROUPS.entrySet()) {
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

      for (Entry<String, JsonElement> var11 : new ArrayList<Entry<String, JsonElement>>(var2.entrySet())) {
         if (isColor((String)var11.getKey())
            && ((JsonElement)var11.getValue()).isJsonPrimitive()
            && ((JsonElement)var11.getValue()).getAsJsonPrimitive().isString()) {
            String var9 = ((JsonElement)var11.getValue()).getAsString().trim();
            byte var12 = 0;
            if (var9.startsWith("#")) {
               try {
                  long var13 = Long.parseLong(var9.substring(1), 16);
                  var12 = (byte)(var9.length() <= 7 ? (int)(4278190080L | var13) : (int)var13);
               } catch (NumberFormatException var8) {
               }
            }

            var2.addProperty((String)var11.getKey(), Integer.valueOf(var12));
         }
      }

      return var2;
   }

   private static void ensureDefaults(LZConfig var0) {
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

               if (var3 < 6) {
                  var2.songChime = false;
               }

               if (var3 < 7) {
                  moveKeys = true;
               }

               if (var3 < 9) {
                  var2.beatGlow = false;
               }

               if (var3 < 11) {
                  var2.twoColorStrength = var2.twoColor ? 0.6F : 0.0F;
                  float var5 = var2.twoColorStrength;
               }

               if (var3 < 10) {
                  var2.customHotbar = false;
               }

               var2.viewLock = false;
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
                  var2.uiTheme = UiTheme.OBSIDIAN_GOLD;
               }

               if (!var1.has("enableGlobalVanillaTheme")) {
                  var2.enableGlobalVanillaTheme = true;
               }

               ensureDefaults(var2);
               var2.configVersion = 21;
               config = var2;
            }
         } catch (Exception var6) {
            LyricsZymu.LOG.warn("Could not read config, using defaults", var6);
         }
      }

      save();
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
      }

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
         var3.configVersion = 21;
         config = var3;
         save();
      } catch (Exception var4) {
         LyricsZymu.LOG.warn("Could not apply profile", var4);
      }
   }

   public static void reset() {
      config = new LZConfig();
      save();
   }

   public static Gson gson() {
      return GSON;
   }

   static {
      GROUPS.put(
         "general",
         new String[]{"enabled", "uiTheme", "enableGlobalVanillaTheme", "uiSounds", "uiVolume", "soundStyle", "songChime", "mediaKeys", "hideInScreenshots"}
      );
      GROUPS.put("music", new String[]{"source", "syncOffsetMs", "lyricOffsetMs"});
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
            "kineticDimension",
            "kineticColorMode",
            "kineticNeonColor",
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
         new String[]{"chroma", "chromaColor"}
      );
      GROUPS.put(
         "topBar",
         new String[]{
            "showTopBar",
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
            "autoPerf", "ultraPerf", "targetFps", "quality", "profile", "fpsBoost", "boostBefore"
         }
      );
      GROUPS.put("positions", new String[]{"topBarX", "topBarY", "screenLyricsX", "screenLyricsY"});
   }
}
