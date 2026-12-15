package Dev.lyricszymu.config;

import Dev.lyricszymu.gui.theme.UiTheme;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.NebulaClient;
import net.fabricmc.loader.api.FabricLoader;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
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

/**
 * Compatibility facade for the migrated LyricsZymu source.
 *
 * <p>All live settings are owned by NebulaConfig and persisted in
 * config/nebulaclient.json. The former LyricsZymu file is read once only,
 * so existing installations retain their settings without maintaining a
 * second writable configuration.</p>
 */
public final class ConfigManager {
    public static boolean moveKeys;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final Map<String, String[]> GROUPS = new LinkedHashMap<>();
    private static final Set<String> DROP = Set.of("connection", "spotifyClientId", "spotifyRefreshToken");

    private ConfigManager() {}

    public static LZConfig get() {
        LZConfig value = NebulaConfig.get().lyricsZymu;
        if (value == null) {
            value = new LZConfig();
            NebulaConfig.get().lyricsZymu = value;
        }
        return value;
    }

    /** Retained for source compatibility and legacy asset locations, not config writes. */
    public static Path dir() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve("lyricszymu");
        try { Files.createDirectories(path); } catch (IOException ignored) {}
        return path;
    }

    private static Path legacyFile() { return dir().resolve("config.json"); }

    private static boolean isColor(String key) {
        return (key.endsWith("Color") && !key.equals("twoColor")
                && !key.equals("world3dNeonColor") && !key.equals("kineticNeonColor"))
                || key.equals("customMain") || key.equals("customA") || key.equals("customB");
    }

    static JsonObject toPretty(LZConfig value) {
        JsonObject flat = GSON.toJsonTree(value).getAsJsonObject();
        JsonObject grouped = new JsonObject();
        grouped.addProperty("_info", "Lyrics Zymu settings stored by Nebula Client.");
        grouped.add("configVersion", flat.remove("configVersion"));
        Set<String> used = new HashSet<>();
        for (Entry<String, String[]> group : GROUPS.entrySet()) {
            JsonObject section = new JsonObject();
            for (String key : group.getValue()) {
                JsonElement element = flat.get(key);
                if (element == null) continue;
                used.add(key);
                if (isColor(key) && element.isJsonPrimitive()
                        && element.getAsJsonPrimitive().isNumber()) {
                    int color = element.getAsInt();
                    element = new JsonPrimitive(color == 0 ? "auto"
                            : (color >>> 24 == 255 ? String.format("#%06X", color & 0xFFFFFF)
                            : String.format("#%08X", color)));
                }
                section.add(key, element);
            }
            grouped.add(group.getKey(), section);
        }
        JsonObject other = new JsonObject();
        for (Entry<String, JsonElement> entry : flat.entrySet()) {
            if (!used.contains(entry.getKey()) && !DROP.contains(entry.getKey())
                    ) other.add(entry.getKey(), entry.getValue());
        }
        if (!other.isEmpty()) grouped.add("other", other);
        return grouped;
    }

    static JsonObject flatten(JsonObject source) {
        JsonObject flat = new JsonObject();
        for (Entry<String, JsonElement> entry : source.entrySet()) {
            JsonElement value = entry.getValue();
            if (value != null && value.isJsonObject()) {
                for (Entry<String, JsonElement> nested : value.getAsJsonObject().entrySet())
                    flat.add(nested.getKey(), nested.getValue());
            } else if (!entry.getKey().startsWith("_")) {
                flat.add(entry.getKey(), value);
            }
        }
        for (Entry<String, JsonElement> entry : new ArrayList<>(flat.entrySet())) {
            if (isColor(entry.getKey()) && entry.getValue().isJsonPrimitive()
                    && entry.getValue().getAsJsonPrimitive().isString()) {
                String color = entry.getValue().getAsString().trim();
                int parsed = 0;
                if (color.startsWith("#")) {
                    try {
                        long raw = Long.parseLong(color.substring(1), 16);
                        parsed = color.length() <= 7 ? (int)(0xFF000000L | raw) : (int)raw;
                    } catch (NumberFormatException ignored) {}
                }
                flat.addProperty(entry.getKey(), parsed);
            }
        }
        return flat;
    }

    private static void ensureDefaults(LZConfig value) {
        if (value.source == null || value.source == LZConfig.Source.ANY
                || value.source == LZConfig.Source.SOUNDCLOUD) value.source = LZConfig.Source.SPOTIFY;
        if (value.uiTheme == null) value.uiTheme = UiTheme.OBSIDIAN_GOLD;
        if (value.world3dLayout == null) value.world3dLayout = LZConfig.WorldLyricLayout.STACKED;
        if (value.world3dColorMode == null) value.world3dColorMode = LZConfig.WorldLyricColorMode.THEME_SYNC;
        if (value.world3dNeonColor == null) value.world3dNeonColor = LZConfig.WorldLyricNeonColor.CYAN;
        if (value.world3dExitMode == null) value.world3dExitMode = LZConfig.WorldLyricExitMode.DEFAULT_FADE;
        if (value.kineticDimension == null) value.kineticDimension = LZConfig.KineticDimension.MODE_2D;
        if (value.kineticColorMode == null) value.kineticColorMode = LZConfig.KineticColorMode.PASTEL;
        if (value.kineticNeonColor == null) value.kineticNeonColor = LZConfig.WorldLyricNeonColor.CYAN;
        if (value.enterAnim == null) value.enterAnim = LZConfig.EnterAnim.WORD;
        if (value.exitAnim == null) value.exitAnim = LZConfig.ExitAnim.FLOAT_UP;
        if (value.topBarShape == null) value.topBarShape = LZConfig.TopBarShape.ISLAND;
        if (value.topBarStyle == null) value.topBarStyle = LZConfig.TopBarStyle.KARAOKE;
        if (value.textStyle == null) value.textStyle = LZConfig.TextStyle.NEON;
        if (value.lyricsStyle == null) value.lyricsStyle = LZConfig.LyricsStyle.FLOATING;
        if (value.songOffsets == null) value.songOffsets = new LinkedHashMap<>();
        if (value.profiles == null) value.profiles = new LinkedHashMap<>();
        value.keysScale = Math.max(0.25F, Math.min(3.0F, value.keysScale));
        value.cpsScale = Math.max(0.25F, Math.min(3.0F, value.cpsScale));
        value.playerScale = Math.max(0.25F, Math.min(3.0F, value.playerScale));
        value.configVersion = 21;
    }

    /** Import old JSON exactly once; never writes back to the legacy location. */
    public static synchronized void load() {
        NebulaConfig owner = NebulaConfig.get();
        if (!owner.lyricsZymuLegacyMigrated) {
            Path old = legacyFile();
            if (Files.isRegularFile(old)) {
                try {
                    JsonObject root = JsonParser.parseString(Files.readString(old, StandardCharsets.UTF_8)).getAsJsonObject();
                    JsonObject flat = flatten(root);
                    LZConfig imported = GSON.fromJson(flat, LZConfig.class);
                    if (imported != null) {
                        int version = flat.has("configVersion") ? flat.get("configVersion").getAsInt() : 1;
                        applyLegacyMigrations(imported, version, flat);
                        owner.lyricsZymu = imported;
                    }
                } catch (Exception failure) {
                    NebulaClient.LOGGER.warn("Could not import legacy LyricsZymu config; retaining Nebula settings", failure);
                    return;
                }
            }
            owner.lyricsZymuLegacyMigrated = true;
        }
        ensureDefaults(get());
        NebulaConfig.save();
    }

    private static void applyLegacyMigrations(LZConfig value, int version, JsonObject source) {
        if (version < 4) value.lyricsStyle = LZConfig.LyricsStyle.FLOATING;
        if (version < 5) value.soundStyle = 0;
        if (version < 6) value.songChime = false;
        if (version < 7) moveKeys = true;
        if (version < 9) value.beatGlow = false;
        if (version < 11) value.twoColorStrength = value.twoColor ? 0.6F : 0.0F;
        if (version < 10) value.customHotbar = false;
        // Preserve explicitly imported user choices. Older migrations used to
        // overwrite these values unconditionally, silently resetting profiles.
        if (!source.has("viewLock")) value.viewLock = false;
        if (version < 12 && !source.has("followView")) value.followView = false;
        if (!source.has("randomPosition")) value.randomPosition = true;
        if (version < 14) value.syncOffsetMs = 0;
        if (version < 15) value.font = "poppins";
        if (version < 16) { value.theme = "lavender"; value.customTheme = false; value.accentColor = 0; value.barColor = 0; }
        if (version < 17) { value.allCaps = true; value.twoColorStrength = 0.0F; }
        if (version < 18) { value.font = "poppins"; value.enterAnim = LZConfig.EnterAnim.NEON; }
        if (version < 19) { value.enterAnim = LZConfig.EnterAnim.WORD; value.twoColorStrength = 0.6F; }
        if (version < 20) {
            if (Set.of("allura", "parisienne", "alexbrush", "sacramento", "greatvibes", "dancing").contains(value.font))
                value.font = "poppins";
            value.showLyrics = true;
        }
        if (version < 21 && "poppins".equals(value.font)) value.font = "righteous";
        if (value.uiTheme == null) value.uiTheme = UiTheme.OBSIDIAN_GOLD;
        if (!source.has("enableGlobalVanillaTheme")) value.enableGlobalVanillaTheme = true;
        ensureDefaults(value);
    }

    /** Saves only the owning Nebula configuration file. */
    public static void save() {
        ensureDefaults(get());
        NebulaConfig.save();
    }

    public static String snapshot() {
        JsonObject result = GSON.toJsonTree(get()).getAsJsonObject();
        for (String key : DROP) result.remove(key);
        return GSON.toJson(result);
    }

    public static String exportCode(String value) {
        return "LZ1:" + Base64.getEncoder().encodeToString(deflate(value.getBytes(StandardCharsets.UTF_8)));
    }

    public static String importCode(String value) {
        if (value == null) return null;
        try {
            String json = value.trim();
            if (json.startsWith("LZ1:"))
                json = new String(inflate(Base64.getDecoder().decode(json.substring(4).replaceAll("\\s", ""))), StandardCharsets.UTF_8);
            else if (!json.startsWith("{")) return null;
            JsonObject flat = flatten(JsonParser.parseString(json).getAsJsonObject());
            LZConfig parsed = GSON.fromJson(flat, LZConfig.class);
            if (parsed == null) return null;
            ensureDefaults(parsed);
            return GSON.toJson(parsed);
        } catch (Exception ignored) {
            return null;
        }
    }

    private static byte[] deflate(byte[] input) {
        Deflater deflater = new Deflater(9);
        deflater.setInput(input);
        deflater.finish();
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        while (!deflater.finished()) output.write(buffer, 0, deflater.deflate(buffer));
        deflater.end();
        return output.toByteArray();
    }

    private static byte[] inflate(byte[] input) throws DataFormatException {
        Inflater inflater = new Inflater();
        inflater.setInput(input);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        while (!inflater.finished()) {
            int count = inflater.inflate(buffer);
            if (count > 0) output.write(buffer, 0, count);
            else if (inflater.needsInput() || inflater.needsDictionary()) break;
        }
        inflater.end();
        return output.toByteArray();
    }

    public static void applySnapshot(String json) {
        try {
            JsonObject flat = flatten(JsonParser.parseString(json).getAsJsonObject());
            LZConfig parsed = GSON.fromJson(flat, LZConfig.class);
            if (parsed == null) return;
            ensureDefaults(parsed);
            NebulaConfig.get().lyricsZymu = parsed;
            NebulaConfig.get().lyricsZymuLegacyMigrated = true;
            NebulaConfig.save();
        } catch (Exception failure) {
            NebulaClient.LOGGER.warn("Could not apply LyricsZymu profile snapshot", failure);
        }
    }

    public static void reset() {
        NebulaConfig.get().lyricsZymu = new LZConfig();
        NebulaConfig.get().lyricsZymuLegacyMigrated = true;
        NebulaConfig.save();
    }

    public static Gson gson() { return GSON; }

    static {
        GROUPS.put("general", new String[]{"enabled","uiTheme","enableGlobalVanillaTheme","uiSounds","uiVolume","soundStyle","songChime","mediaKeys","hideInScreenshots"});
        GROUPS.put("music", new String[]{"source","syncOffsetMs","lyricOffsetMs"});
        GROUPS.put("lyrics", new String[]{"lyricsOn","showLyrics","lyricsStyle","world3dFollowCamera","world3dLayout","world3dColorMode","world3dNeonColor","world3dExitMode","kineticDimension","kineticColorMode","kineticNeonColor","sentenceMode","allCaps","floatHeight","skyWords","randomPosition","followView","viewLock","showUnderground","musicNotes","lyricsScale","lyricsDistance","skyDistance","textShadow","shadowColor","textOpacity","maxLines","varySizes","arcLayout","enterAnim","exitAnim","animSpeed"});
        GROUPS.put("style", new String[]{"font","textStyle","theme","customTheme","singleColor","customMain","customA","customB","twoColor","twoColorStrength","twoColorColor","glow","beatGlow","accentColor"});
        GROUPS.put("sky", new String[]{"chroma","chromaColor"});
        GROUPS.put("topBar", new String[]{"showTopBar","topBarShape","customHotbar","hotbarColor","hotbarBarColor","topBarStyle","topBarFont","topBarScale","barColor","clock","ping","fps","showOnlyWhenPlaying","hideWhenStopped","dimWhenIdle"});
        GROUPS.put("performance", new String[]{"autoPerf","ultraPerf","targetFps","quality","profile","fpsBoost","boostBefore"});
        GROUPS.put("extraHud", new String[]{"hudKeys","hudCps","hudPlayer","hudPlayerLyrics","keysX","keysY","cpsX","cpsY","playerX","playerY","keysScale","cpsScale","playerScale","hudColorMode"});
        GROUPS.put("profiles", new String[]{"profiles"});
        GROUPS.put("positions", new String[]{"topBarX","topBarY","screenLyricsX","screenLyricsY"});
    }
}
