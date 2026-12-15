package dev.nebula.client.config;

import Dev.lyricszymu.config.LZConfig;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.nebula.client.NebulaClient;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Single configuration object shared by both UI modes (portrait In-Game and landscape Mod Menu).
 * Stored as JSON in {@code config/nebulaclient.json}.
 */
public final class NebulaConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static NebulaConfig instance = new NebulaConfig();

    // ---- theme ----
    public String theme = "nebula_aurora";
    public int customBg = 0x120A26;
    public int customAccent = 0xA855F7;
    public int customGradient = 0x4C1D95;
    public boolean glowEnabled = true;
    public int glow = 70;              // 0..100

    // ---- font ----
    public String font = "inter";
    /** UI language is a client preference and is intentionally not copied from profiles. */
    public String language = "en_us";

    // ---- liquid glass ----
    public boolean liquidGlass = true;
    public int blur = 60;              // 0..100
    public int transparency = 55;      // 0..100
    public int glassStrength = 60;     // 0..100

    // ---- interface ----
    public int uiScale = 100;          // 60..140 (%)
    public boolean animations = true;
    public int quality = 1;            // 0 low, 1 medium, 2 high (decorative effects)
    public boolean nebulaTitle = true;   // replace Minecraft's title screen
    public boolean menuSkin = true;      // Nebula background + buttons on Minecraft menus
    public boolean sound = true;
    public int soundVolume = 60;       // 0..100
    public int animSpeed = 100;        // 50..200 (%)
    public boolean adaptiveUi = true;   // lower decorative quality when frame time exceeds target
    public int targetUiFps = 90;
    public boolean glossyEnabled = true;
    public boolean autoSave = true;
    public boolean moduleNotifications = true;
    public boolean moduleSounds = true;

    // ---- module registry (UI state; gameplay hooks are registered separately) ----
    public Map<String, Boolean> moduleStates = new LinkedHashMap<>();
    public Set<String> favoriteModules = new LinkedHashSet<>();
    public List<String> recentModules = new ArrayList<>();
    public String performancePreset = "Custom";
    public int renderDistance = 3;
    public int simulationDistance = 5;
    public int crosshairSize = 100;
    public int crosshairThickness = 2;
    public int crosshairColor = 0xFFFFFF;
    public int nametagDistance = 64;
    public boolean hudEnabled = true;
    public boolean hudBackground = true;
    public int hudScale = 100;
    public int hudTransparency = 75;
    public int hudTextColor = 0xF1F3FF;
    public int hudAccentColor = 0x9C8BFF;
    public int hudX = 12;
    public int hudY = 42;
    public int hitColor = 0xFF5D86;
    public int blockOutlineColor = 0x79DFFF;
    public int containerHighlightColor = 0xA78BFA;
    public boolean starterKitEnabled = true;
    /** Local single-player profile toggle only; this is not an authenticated paid entitlement. */
    public boolean starterKitPremiumLocal = false;
    public boolean survivalFlight = false;
    public boolean runFast = false;

    // ---- LyricsZymu full source configuration (persisted in this single Nebula file) ----
    public LZConfig lyricsZymu = new LZConfig();
    /** True after the one-time import of config/lyricszymu/config.json. */
    public boolean lyricsZymuLegacyMigrated = false;

    // ---- LyricsZymu presentation preferences (Nebula-owned, renderer-neutral) ----
    public String lyricsStyle = "KINETIC";
    public String lyricsPosition = "BOTTOM_CENTER";
    public int lyricsScale = 100;       // 50..250 percent
    public int lyricsOpacity = 100;     // 0..100 percent
    public int lyricsGlow = 35;         // 0..100 percent
    public boolean lyricsAnimated = true;
    public boolean lyricsExtraEffects = true;

    // ---- Cyberspace visual module ----
    public boolean cyberspaceEnabled = false;
    public boolean cyberspaceGroundEnabled = true;
    public boolean cyberspaceSkyEnabled = true;
    public boolean cyberspaceAtmosphereEnabled = true;
    public boolean cyberspaceCircuitEnabled = true;
    public boolean cyberspaceEnergyEnabled = true;
    public boolean cyberspaceScanEnabled = true;
    public boolean cyberspaceHologramEnabled = true;
    public int cyberspaceHologramOpacity = 82; // 0..100 percent
    public int cyberspacePlayerSkinOpacity = 100; // 0..100 percent; vanilla player skin
    public int cyberspaceAnimationSpeed = 100; // 25..200 percent
    public int cyberspaceGlowIntensity = 70;   // 0..100
    public int cyberspaceEffectDensity = 65;    // 25..100
    public int cyberspaceFogIntensity = 70;     // 0..100


    // ---- Shockwave tuning ----

    // ---- Custom Sky ----
    public boolean customSkyEnabled = false;
    public String customSkyPreset = "cosmic_sunset";
    public String customSkyTexture = "custom.png";
    public boolean customSkyPngEnabled = true;
    public int customSkyRotation = 0;       // 0..360 degrees
    public int customSkyBrightness = 100;   // 0..200 percent
    public int customSkyOpacity = 100;      // 0..100 percent
    public int customSkyScale = 100;        // 25..300 percent
    public int customSkySpeed = 100;        // 0..300 percent
    public int customSkyDawnColor = 0xF2A7A0;
    public int customSkyDayColor = 0x4D91D8;
    public int customSkyDuskColor = 0xE98B91;
    public int customSkyNightColor = 0x090D2B;
    public int customSkyTime = 1200;          // 0..24000 world-time slider
    public int customSkyGradientStrength = 100;
    public boolean customSkyGradientEnabled = true;
    public boolean customSkyMilkyWay = true;
    public boolean customSkyClouds = false;
    public boolean customSkyStars = true;
    public boolean customSkyAurora = false;
    public boolean customSkyComets = true;
    /** Assets are stored in config/nebula/sky/. */

    // ---- Premium license metadata (preserved by profiles and settings reset) ----
    public String premiumLicenseId = "";
    public String premiumDeviceId = "";
    public long premiumExpiresAt = 0L;
    /** Timestamp used to reconcile the main config with the dedicated license backup. */
    public long premiumUpdatedAt = 0L;

    // ---- Server Policy Gate + Auto/Trigger Bot/Macro options ----
    /** Server addresses (host or host:port) whose rules allow Auto / Trigger Bot / Macro modules. */
    public List<String> serverAllowlist = new ArrayList<>();
    public int triggerDelay = 0;            // 0..20 fixed ticks on target before attacking
    public int triggerMaxDistance = 3;      // 1..3 blocks (vanilla reach is 3)
    public boolean triggerPlayers = false;  // players are only ever targeted where the gate allows
    public boolean triggerOnlyWeapon = true;
    public List<String> triggerFriends = new ArrayList<>();
    public int macroStepDelay = 2;          // 1..20 ticks between macro steps
    public int farmRadius = 6;              // 1..12 blocks searched around the player
    public int farmCrops = 0xF;              // bitmask: wheat, carrots, potatoes, beetroot
    public int miningDirection = 0;         // explore direction: 0 N, 1 E, 2 S, 3 W
    public int miningOres = (1 << 1) | (1 << 6);  // bitmask: coal, iron, copper, gold, redstone, lapis, diamond, emerald
    public int miningSearchRadius = 16;     // 8..24 blocks
    public boolean miningExplore = true;    // dig in the explore direction when no wanted ore is visible
    public int miningMinHealth = 8;         // stop at or below this many half-hearts
    public int miningMinDurability = 10;    // stop when the tool has this few uses left
    /** Key per automation module id (mirrors the KeyMapping so profiles carry it). */
    public Map<String, String> moduleKeys = new LinkedHashMap<>();
    /** PvP module option values by key (see PvpModules); missing keys use the module default. */
    public Map<String, Integer> pvpOptions = new LinkedHashMap<>();

    // ---- in-game portrait panel position, normalised 0..1 over the free area ----
    public float panelX = 0.88f;
    public float panelY = 0.5f;

    // ---- keybind (mirrors the KeyMapping, so it survives even if options.txt is reset) ----
    public String openKey = "key.keyboard.f12";

    public String lastPage = "MAIN_MENU";

    public static NebulaConfig get() {
        return instance;
    }

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("nebulaclient.json");
    }

    public static void load() {
        Path p = path();
        if (Files.exists(p)) {
            try (Reader r = Files.newBufferedReader(p, StandardCharsets.UTF_8)) {
                NebulaConfig loaded = GSON.fromJson(r, NebulaConfig.class);
                if (loaded != null) {
                    instance = loaded;
                }
            } catch (Exception e) {
                NebulaClient.LOGGER.warn("Could not read nebulaclient.json, using defaults", e);
                instance = new NebulaConfig();
            }
        }
        instance.sanitize();
        save();
    }

    public static void save() {
        try {
            Path p = path();
            Files.createDirectories(p.getParent());
            instance.sanitize();
            Path tmp = p.resolveSibling(p.getFileName() + ".tmp");
            try (Writer w = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
                GSON.toJson(instance, w);
            }
            try {
                Files.move(tmp, p, java.nio.file.StandardCopyOption.REPLACE_EXISTING,
                        java.nio.file.StandardCopyOption.ATOMIC_MOVE);
            } catch (java.nio.file.AtomicMoveNotSupportedException ignored) {
                Files.move(tmp, p, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            NebulaClient.LOGGER.warn("Could not save nebulaclient.json", e);
        }
    }

    /** Resets everything except the key bind and panel position. */
    public void resetSettings() {
        NebulaConfig d = new NebulaConfig();
        theme = d.theme;
        customBg = d.customBg;
        customAccent = d.customAccent;
        customGradient = d.customGradient;
        glowEnabled = d.glowEnabled;
        glow = d.glow;
        font = d.font;
        language = d.language;
        liquidGlass = d.liquidGlass;
        blur = d.blur;
        transparency = d.transparency;
        glassStrength = d.glassStrength;
        uiScale = d.uiScale;
        animations = d.animations;
        quality = d.quality;
        nebulaTitle = d.nebulaTitle;
        menuSkin = d.menuSkin;
        sound = d.sound;
        soundVolume = d.soundVolume;
        animSpeed = d.animSpeed;
        adaptiveUi = d.adaptiveUi;
        targetUiFps = d.targetUiFps;
        glossyEnabled = d.glossyEnabled;
        autoSave = d.autoSave;
        moduleNotifications = d.moduleNotifications;
        moduleSounds = d.moduleSounds;
        moduleStates = new LinkedHashMap<>();
        favoriteModules = new LinkedHashSet<>();
        recentModules = new ArrayList<>();
        performancePreset = d.performancePreset;
        renderDistance = d.renderDistance;
        simulationDistance = d.simulationDistance;
        crosshairSize = d.crosshairSize;
        crosshairThickness = d.crosshairThickness;
        crosshairColor = d.crosshairColor;
        nametagDistance = d.nametagDistance;
        hudEnabled = d.hudEnabled;
        hudBackground = d.hudBackground;
        hudScale = d.hudScale;
        hudTransparency = d.hudTransparency;
        hudTextColor = d.hudTextColor;
        hudAccentColor = d.hudAccentColor;
        hudX = d.hudX;
        hudY = d.hudY;
        hitColor = d.hitColor;
        blockOutlineColor = d.blockOutlineColor;
        containerHighlightColor = d.containerHighlightColor;
        starterKitEnabled = d.starterKitEnabled;
        starterKitPremiumLocal = d.starterKitPremiumLocal;
        survivalFlight = d.survivalFlight;
        runFast = d.runFast;
        lyricsZymu = new LZConfig();
        lyricsStyle = d.lyricsStyle;
        lyricsPosition = d.lyricsPosition;
        lyricsScale = d.lyricsScale;
        lyricsOpacity = d.lyricsOpacity;
        lyricsGlow = d.lyricsGlow;
        lyricsAnimated = d.lyricsAnimated;
        lyricsExtraEffects = d.lyricsExtraEffects;
        cyberspaceEnabled = d.cyberspaceEnabled;
        cyberspaceGroundEnabled = d.cyberspaceGroundEnabled;
        cyberspaceSkyEnabled = d.cyberspaceSkyEnabled;
        cyberspaceAtmosphereEnabled = d.cyberspaceAtmosphereEnabled;
        cyberspaceCircuitEnabled = d.cyberspaceCircuitEnabled;
        cyberspaceEnergyEnabled = d.cyberspaceEnergyEnabled;
        cyberspaceScanEnabled = d.cyberspaceScanEnabled;
        cyberspaceHologramEnabled = d.cyberspaceHologramEnabled;
        cyberspaceHologramOpacity = d.cyberspaceHologramOpacity;
        cyberspacePlayerSkinOpacity = d.cyberspacePlayerSkinOpacity;
        cyberspaceAnimationSpeed = d.cyberspaceAnimationSpeed;
        cyberspaceGlowIntensity = d.cyberspaceGlowIntensity;
        cyberspaceEffectDensity = d.cyberspaceEffectDensity;
        cyberspaceFogIntensity = d.cyberspaceFogIntensity;
        customSkyEnabled = d.customSkyEnabled;
        customSkyPreset = d.customSkyPreset;
        customSkyTexture = d.customSkyTexture;
        customSkyPngEnabled = d.customSkyPngEnabled;
        customSkyRotation = d.customSkyRotation;
        customSkyBrightness = d.customSkyBrightness;
        customSkyOpacity = d.customSkyOpacity;
        customSkyScale = d.customSkyScale;
        customSkySpeed = d.customSkySpeed;
        customSkyDawnColor = d.customSkyDawnColor;
        customSkyDayColor = d.customSkyDayColor;
        customSkyDuskColor = d.customSkyDuskColor;
        customSkyNightColor = d.customSkyNightColor;
        customSkyTime = d.customSkyTime;
        customSkyGradientStrength = d.customSkyGradientStrength;
        customSkyGradientEnabled = d.customSkyGradientEnabled;
        customSkyMilkyWay = d.customSkyMilkyWay;
        customSkyClouds = d.customSkyClouds;
        customSkyStars = d.customSkyStars;
        customSkyAurora = d.customSkyAurora;
        customSkyComets = d.customSkyComets;
        serverAllowlist = new ArrayList<>();
        pvpOptions = new LinkedHashMap<>();
        triggerDelay = d.triggerDelay;
        triggerMaxDistance = d.triggerMaxDistance;
        triggerPlayers = d.triggerPlayers;
        triggerOnlyWeapon = d.triggerOnlyWeapon;
        triggerFriends = new ArrayList<>();
        macroStepDelay = d.macroStepDelay;
        farmRadius = d.farmRadius;
        farmCrops = d.farmCrops;
        miningDirection = d.miningDirection;
        miningOres = d.miningOres;
        miningSearchRadius = d.miningSearchRadius;
        miningExplore = d.miningExplore;
        miningMinHealth = d.miningMinHealth;
        miningMinDurability = d.miningMinDurability;
    }

    public void resetPanelPosition() {
        NebulaConfig d = new NebulaConfig();
        panelX = d.panelX;
        panelY = d.panelY;
    }

    /** Applies profile settings, including module state and the open/close keybind. */
    public void applyProfile(NebulaConfig p) {
        theme = p.theme;
        openKey = p.openKey == null ? "key.keyboard.f12" : p.openKey;
        customBg = p.customBg;
        customAccent = p.customAccent;
        customGradient = p.customGradient;
        glowEnabled = p.glowEnabled;
        glow = p.glow;
        font = p.font;
        liquidGlass = p.liquidGlass;
        blur = p.blur;
        transparency = p.transparency;
        glassStrength = p.glassStrength;
        uiScale = p.uiScale;
        animations = p.animations;
        quality = p.quality;
        sound = p.sound;
        soundVolume = p.soundVolume;
        animSpeed = p.animSpeed;
        adaptiveUi = p.adaptiveUi;
        targetUiFps = p.targetUiFps;
        glossyEnabled = p.glossyEnabled;
        autoSave = p.autoSave;
        moduleNotifications = p.moduleNotifications;
        moduleSounds = p.moduleSounds;
        moduleStates = p.moduleStates == null ? new LinkedHashMap<>() : new LinkedHashMap<>(p.moduleStates);
        favoriteModules = p.favoriteModules == null ? new LinkedHashSet<>() : new LinkedHashSet<>(p.favoriteModules);
        recentModules = p.recentModules == null ? new ArrayList<>() : new ArrayList<>(p.recentModules);
        performancePreset = p.performancePreset;
        renderDistance = p.renderDistance;
        simulationDistance = p.simulationDistance;
        crosshairSize = p.crosshairSize;
        crosshairThickness = p.crosshairThickness;
        crosshairColor = p.crosshairColor;
        nametagDistance = p.nametagDistance;
        hudEnabled = p.hudEnabled;
        hudBackground = p.hudBackground;
        hudScale = p.hudScale;
        hudTransparency = p.hudTransparency;
        hudTextColor = p.hudTextColor;
        hudAccentColor = p.hudAccentColor;
        hudX = p.hudX;
        hudY = p.hudY;
        hitColor = p.hitColor;
        blockOutlineColor = p.blockOutlineColor;
        containerHighlightColor = p.containerHighlightColor;
        starterKitEnabled = p.starterKitEnabled;
        starterKitPremiumLocal = p.starterKitPremiumLocal;
        survivalFlight = p.survivalFlight;
        runFast = p.runFast;
        lyricsZymu = p.lyricsZymu == null ? new LZConfig() : GSON.fromJson(GSON.toJson(p.lyricsZymu), LZConfig.class);
        lyricsStyle = p.lyricsStyle;
        lyricsPosition = p.lyricsPosition;
        lyricsScale = p.lyricsScale;
        lyricsOpacity = p.lyricsOpacity;
        lyricsGlow = p.lyricsGlow;
        lyricsAnimated = p.lyricsAnimated;
        lyricsExtraEffects = p.lyricsExtraEffects;
        cyberspaceEnabled = p.cyberspaceEnabled;
        cyberspaceGroundEnabled = p.cyberspaceGroundEnabled;
        cyberspaceSkyEnabled = p.cyberspaceSkyEnabled;
        cyberspaceAtmosphereEnabled = p.cyberspaceAtmosphereEnabled;
        cyberspaceCircuitEnabled = p.cyberspaceCircuitEnabled;
        cyberspaceEnergyEnabled = p.cyberspaceEnergyEnabled;
        cyberspaceScanEnabled = p.cyberspaceScanEnabled;
        cyberspaceHologramEnabled = p.cyberspaceHologramEnabled;
        cyberspaceHologramOpacity = p.cyberspaceHologramOpacity;
        cyberspacePlayerSkinOpacity = p.cyberspacePlayerSkinOpacity;
        cyberspaceAnimationSpeed = p.cyberspaceAnimationSpeed;
        cyberspaceGlowIntensity = p.cyberspaceGlowIntensity;
        cyberspaceEffectDensity = p.cyberspaceEffectDensity;
        cyberspaceFogIntensity = p.cyberspaceFogIntensity;
        customSkyEnabled = p.customSkyEnabled;
        customSkyPreset = p.customSkyPreset;
        customSkyTexture = p.customSkyTexture;
        customSkyPngEnabled = p.customSkyPngEnabled;
        customSkyRotation = p.customSkyRotation;
        customSkyBrightness = p.customSkyBrightness;
        customSkyOpacity = p.customSkyOpacity;
        customSkyScale = p.customSkyScale;
        customSkySpeed = p.customSkySpeed;
        customSkyDawnColor = p.customSkyDawnColor;
        customSkyDayColor = p.customSkyDayColor;
        customSkyDuskColor = p.customSkyDuskColor;
        customSkyNightColor = p.customSkyNightColor;
        customSkyTime = p.customSkyTime;
        customSkyGradientStrength = p.customSkyGradientStrength;
        customSkyGradientEnabled = p.customSkyGradientEnabled;
        customSkyMilkyWay = p.customSkyMilkyWay;
        customSkyClouds = p.customSkyClouds;
        customSkyStars = p.customSkyStars;
        customSkyAurora = p.customSkyAurora;
        customSkyComets = p.customSkyComets;
        serverAllowlist = p.serverAllowlist == null ? new ArrayList<>() : new ArrayList<>(p.serverAllowlist);
        pvpOptions = p.pvpOptions == null ? new LinkedHashMap<>() : new LinkedHashMap<>(p.pvpOptions);
        triggerDelay = p.triggerDelay;
        triggerMaxDistance = p.triggerMaxDistance;
        triggerPlayers = p.triggerPlayers;
        triggerOnlyWeapon = p.triggerOnlyWeapon;
        triggerFriends = p.triggerFriends == null ? new ArrayList<>() : new ArrayList<>(p.triggerFriends);
        macroStepDelay = p.macroStepDelay;
        farmRadius = p.farmRadius;
        farmCrops = p.farmCrops;
        miningDirection = p.miningDirection;
        miningOres = p.miningOres;
        miningSearchRadius = p.miningSearchRadius;
        miningExplore = p.miningExplore;
        miningMinHealth = p.miningMinHealth;
        miningMinDurability = p.miningMinDurability;
        moduleKeys = p.moduleKeys == null ? new LinkedHashMap<>() : new LinkedHashMap<>(p.moduleKeys);
        sanitize();
    }

    /** Snapshot used when saving a profile. */
    public NebulaConfig copy() {
        return GSON.fromJson(GSON.toJson(this), NebulaConfig.class);
    }

    public static Gson gson() {
        return GSON;
    }

    public void sanitize() {
        // Keep license metadata well-formed even when older or partially-written JSON contains nulls.
        premiumLicenseId = premiumLicenseId == null ? "" : premiumLicenseId.trim();
        premiumDeviceId = premiumDeviceId == null ? "" : premiumDeviceId.trim();
        premiumExpiresAt = Math.max(0L, premiumExpiresAt);
        premiumUpdatedAt = Math.max(0L, premiumUpdatedAt);
        if (lyricsZymu == null) lyricsZymu = new LZConfig();
        if (lyricsZymu.songOffsets == null) lyricsZymu.songOffsets = new LinkedHashMap<>();
        if (lyricsZymu.source == null || lyricsZymu.source == LZConfig.Source.ANY || lyricsZymu.source == LZConfig.Source.SOUNDCLOUD) lyricsZymu.source = LZConfig.Source.SPOTIFY;
        if (lyricsZymu.uiTheme == null) lyricsZymu.uiTheme = Dev.lyricszymu.gui.theme.UiTheme.OBSIDIAN_GOLD;
        if (lyricsZymu.lyricsStyle == null) lyricsZymu.lyricsStyle = LZConfig.LyricsStyle.FLOATING;
        if (lyricsZymu.world3dLayout == null) lyricsZymu.world3dLayout = LZConfig.WorldLyricLayout.STACKED;
        if (lyricsZymu.world3dColorMode == null) lyricsZymu.world3dColorMode = LZConfig.WorldLyricColorMode.THEME_SYNC;
        if (lyricsZymu.world3dNeonColor == null) lyricsZymu.world3dNeonColor = LZConfig.WorldLyricNeonColor.CYAN;
        if (lyricsZymu.world3dExitMode == null) lyricsZymu.world3dExitMode = LZConfig.WorldLyricExitMode.DEFAULT_FADE;
        if (lyricsZymu.kineticDimension == null) lyricsZymu.kineticDimension = LZConfig.KineticDimension.MODE_2D;
        if (lyricsZymu.kineticColorMode == null) lyricsZymu.kineticColorMode = LZConfig.KineticColorMode.PASTEL;
        if (lyricsZymu.kineticNeonColor == null) lyricsZymu.kineticNeonColor = LZConfig.WorldLyricNeonColor.CYAN;
        if (lyricsZymu.enterAnim == null) lyricsZymu.enterAnim = LZConfig.EnterAnim.WORD;
        if (lyricsZymu.exitAnim == null) lyricsZymu.exitAnim = LZConfig.ExitAnim.FLOAT_UP;
        if (lyricsZymu.topBarShape == null) lyricsZymu.topBarShape = LZConfig.TopBarShape.ISLAND;
        if (lyricsZymu.topBarStyle == null) lyricsZymu.topBarStyle = LZConfig.TopBarStyle.KARAOKE;
        if (lyricsZymu.textStyle == null) lyricsZymu.textStyle = LZConfig.TextStyle.NEON;
        if (lyricsZymu.enterAnim == null) lyricsZymu.enterAnim = LZConfig.EnterAnim.WORD;
        if (lyricsZymu.exitAnim == null) lyricsZymu.exitAnim = LZConfig.ExitAnim.FLOAT_UP;
        if (lyricsZymu.kineticDimension == null) lyricsZymu.kineticDimension = LZConfig.KineticDimension.MODE_2D;
        if (lyricsZymu.kineticColorMode == null) lyricsZymu.kineticColorMode = LZConfig.KineticColorMode.PASTEL;
        if (lyricsZymu.kineticNeonColor == null) lyricsZymu.kineticNeonColor = LZConfig.WorldLyricNeonColor.CYAN;
        if (lyricsZymu.world3dLayout == null) lyricsZymu.world3dLayout = LZConfig.WorldLyricLayout.STACKED;
        if (lyricsZymu.world3dColorMode == null) lyricsZymu.world3dColorMode = LZConfig.WorldLyricColorMode.THEME_SYNC;
        if (lyricsZymu.world3dNeonColor == null) lyricsZymu.world3dNeonColor = LZConfig.WorldLyricNeonColor.CYAN;
        if (lyricsZymu.world3dExitMode == null) lyricsZymu.world3dExitMode = LZConfig.WorldLyricExitMode.DEFAULT_FADE;
        if (lyricsZymu.lyricsStyle == null) lyricsZymu.lyricsStyle = LZConfig.LyricsStyle.FLOATING;
        if (lyricsZymu.source == null) lyricsZymu.source = LZConfig.Source.SPOTIFY;
        if (lyricsZymu.font == null || lyricsZymu.font.isBlank()) lyricsZymu.font = "inter";
        if (lyricsZymu.theme == null || Dev.lyricszymu.render.Themes.ALL.stream().noneMatch(theme -> theme.id().equals(lyricsZymu.theme))) lyricsZymu.theme = "lavender";
        if (lyricsZymu.profiles == null) lyricsZymu.profiles = new LinkedHashMap<>();
        if (lyricsZymu.songOffsets == null) lyricsZymu.songOffsets = new LinkedHashMap<>();
        lyricsZymu.configVersion = 21;
        // Clamp persisted LyricsZymu values defensively. Math.min/max alone
        // preserve NaN, which can otherwise poison render transforms and HUD layout.
        lyricsZymu.uiVolume = clampFinite(lyricsZymu.uiVolume, 0.0F, 1.0F, 0.6F);
        lyricsZymu.animSpeed = clampFinite(lyricsZymu.animSpeed, 0.1F, 3.0F, 1.0F);
        lyricsZymu.textOpacity = clampFinite(lyricsZymu.textOpacity, 0.0F, 1.0F, 1.0F);
        lyricsZymu.lyricsScale = clampFinite(lyricsZymu.lyricsScale, 0.25F, 3.0F, 0.8F);
        lyricsZymu.floatHeight = clampFinite(lyricsZymu.floatHeight, -6.0F, 12.0F, 0.0F);
        lyricsZymu.lyricsDistance = clampFinite(lyricsZymu.lyricsDistance, 0.75F, 1.35F, 1.0F);
        lyricsZymu.skyDistance = clampFinite(lyricsZymu.skyDistance, 20.0F, 300.0F, 150.0F);
        lyricsZymu.twoColorStrength = clampFinite(lyricsZymu.twoColorStrength, 0.0F, 1.0F, 0.6F);
        lyricsZymu.topBarScale = clampFinite(lyricsZymu.topBarScale, 0.5F, 2.0F, 1.0F);
        lyricsZymu.topBarX = clampFinite(lyricsZymu.topBarX, 0.0F, 1.0F, 0.5F);
        lyricsZymu.topBarY = clampFinite(lyricsZymu.topBarY, 0.0F, 1.0F, 0.02F);
        lyricsZymu.screenLyricsX = clampFinite(lyricsZymu.screenLyricsX, 0.0F, 1.0F, 0.5F);
        lyricsZymu.screenLyricsY = clampFinite(lyricsZymu.screenLyricsY, 0.0F, 1.0F, 0.32F);
        lyricsZymu.keysScale = clampFinite(lyricsZymu.keysScale, 0.5F, 2.0F, 1.0F);
        lyricsZymu.cpsScale = clampFinite(lyricsZymu.cpsScale, 0.5F, 2.0F, 1.0F);
        lyricsZymu.playerScale = clampFinite(lyricsZymu.playerScale, 0.5F, 2.0F, 1.0F);
        lyricsZymu.keysX = clampFinite(lyricsZymu.keysX, -1.0F, 1.0F, -1.0F);
        lyricsZymu.keysY = clampFinite(lyricsZymu.keysY, -1.0F, 1.0F, -1.0F);
        lyricsZymu.cpsX = clampFinite(lyricsZymu.cpsX, -1.0F, 1.0F, -1.0F);
        lyricsZymu.cpsY = clampFinite(lyricsZymu.cpsY, -1.0F, 1.0F, -1.0F);
        lyricsZymu.playerX = clampFinite(lyricsZymu.playerX, -1.0F, 1.0F, -1.0F);
        lyricsZymu.playerY = clampFinite(lyricsZymu.playerY, -1.0F, 1.0F, -1.0F);
        lyricsZymu.maxLines = clamp(lyricsZymu.maxLines, 1, 8);
        lyricsZymu.targetFps = clamp(lyricsZymu.targetFps, 20, 240);
        lyricsZymu.quality = clamp(lyricsZymu.quality, 0, 2);
        if (lyricsStyle == null || lyricsStyle.isBlank()) lyricsStyle = "KINETIC";
        if (lyricsPosition == null || lyricsPosition.isBlank()) lyricsPosition = "BOTTOM_CENTER";
        lyricsStyle = dev.nebula.client.music.lyrics.LyricsStyleSettings.Style
                .fromSourceName(lyricsStyle).name();
        try {
            lyricsPosition = dev.nebula.client.music.lyrics.LyricsStyleSettings.Position
                    .valueOf(lyricsPosition.trim().toUpperCase(java.util.Locale.ROOT)).name();
        } catch (IllegalArgumentException ignored) {
            lyricsPosition = "BOTTOM_CENTER";
        }
        lyricsScale = clamp(lyricsScale, 50, 250);
        lyricsOpacity = clamp(lyricsOpacity, 0, 100);
        lyricsGlow = clamp(lyricsGlow, 0, 100);
        if (theme == null) theme = "nebula_aurora";
        if (font == null) font = "inter";
        if (language == null || !dev.nebula.client.ui.LanguageManager.isSupported(language)) language = "en_us";
        if (openKey == null) openKey = "key.keyboard.f12";
        if (lastPage == null) lastPage = "MAIN_MENU";
        glow = clamp(glow, 0, 100);
        cyberspaceAnimationSpeed = clamp(cyberspaceAnimationSpeed, 25, 200);
        cyberspaceGlowIntensity = clamp(cyberspaceGlowIntensity, 0, 100);
        cyberspaceEffectDensity = clamp(cyberspaceEffectDensity, 25, 100);
        cyberspaceFogIntensity = clamp(cyberspaceFogIntensity, 0, 100);
        cyberspaceHologramOpacity = clamp(cyberspaceHologramOpacity, 0, 100);
        cyberspacePlayerSkinOpacity = clamp(cyberspacePlayerSkinOpacity, 0, 100);
        if (customSkyPreset == null) customSkyPreset = "cosmic_sunset";
        if (customSkyTexture == null || customSkyTexture.isBlank()) customSkyTexture = "custom.png";
        try {
            String fileName = java.nio.file.Path.of(customSkyTexture).getFileName().toString();
            customSkyTexture = fileName.isBlank() ? "custom.png" : fileName;
        } catch (java.nio.file.InvalidPathException ignored) {
            customSkyTexture = "custom.png";
        }
        customSkyRotation = clamp(customSkyRotation, 0, 360);
        customSkyBrightness = clamp(customSkyBrightness, 0, 200);
        customSkyOpacity = clamp(customSkyOpacity, 0, 100);
        customSkyScale = clamp(customSkyScale, 25, 300);
        customSkySpeed = clamp(customSkySpeed, 0, 300);
        customSkyTime = clamp(customSkyTime, 0, 24000);
        customSkyGradientStrength = clamp(customSkyGradientStrength, 0, 100);
        blur = clamp(blur, 0, 100);
        transparency = clamp(transparency, 0, 100);
        glassStrength = clamp(glassStrength, 0, 100);
        uiScale = clamp(uiScale, 60, 140);
        animSpeed = clamp(animSpeed, 50, 200);
        soundVolume = clamp(soundVolume, 0, 100);
        quality = clamp(quality, 0, 2);
        targetUiFps = clamp(targetUiFps, 30, 144);
        renderDistance = clamp(renderDistance, 2, 32);
        simulationDistance = clamp(simulationDistance, 5, 32);
        crosshairSize = clamp(crosshairSize, 25, 300);
        crosshairThickness = clamp(crosshairThickness, 1, 8);
        nametagDistance = clamp(nametagDistance, 8, 256);
        hudScale = clamp(hudScale, 50, 200);
        hudTransparency = clamp(hudTransparency, 0, 100);
        hudTextColor &= 0xFFFFFF;
        hudAccentColor &= 0xFFFFFF;
        hudX = clamp(hudX, 0, 4096);
        hudY = clamp(hudY, 0, 4096);
        hitColor &= 0xFFFFFF;
        blockOutlineColor &= 0xFFFFFF;
        containerHighlightColor &= 0xFFFFFF;
        crosshairColor &= 0xFFFFFF;
        if (serverAllowlist == null) serverAllowlist = new ArrayList<>();
        if (triggerFriends == null) triggerFriends = new ArrayList<>();
        if (pvpOptions == null) pvpOptions = new LinkedHashMap<>();
        triggerDelay = clamp(triggerDelay, 0, 20);
        triggerMaxDistance = clamp(triggerMaxDistance, 1, 3);
        macroStepDelay = clamp(macroStepDelay, 1, 20);
        farmRadius = clamp(farmRadius, 1, 12);
        farmCrops &= 0xF;
        miningSearchRadius = clamp(miningSearchRadius, 8, 24);
        miningOres &= 0xFF;
        miningDirection = clamp(miningDirection, 0, 3);
        miningMinHealth = clamp(miningMinHealth, 2, 19);
        miningMinDurability = clamp(miningMinDurability, 5, 100);
        if (moduleKeys == null) moduleKeys = new LinkedHashMap<>();
        if (performancePreset == null) performancePreset = "Custom";
        if (moduleStates == null) moduleStates = new LinkedHashMap<>();
        // Migrate the original catalogue-generated IDs to runtime handler IDs.
        Map<String, String> legacyCombatIds = Map.ofEntries(
                Map.entry("antianvil", "anti_anvil"), Map.entry("antibed", "anti_bed"),
                Map.entry("autoanvil", "auto_anvil"), Map.entry("autoarmor", "auto_armor"),
                Map.entry("autocity", "auto_city"), Map.entry("autototem", "auto_totem"),
                Map.entry("autotrap", "auto_trap"), Map.entry("autoweapon", "auto_weapon"),
                Map.entry("autoweb", "auto_web"), Map.entry("bedaura", "bed_aura"),
                Map.entry("holefiller", "hole_filler"), Map.entry("killaura", "kill_aura"),
                Map.entry("selfanvil", "self_anvil"), Map.entry("selftrap", "self_trap"),
                Map.entry("selfweb", "self_web"));
        legacyCombatIds.forEach((oldId, newId) -> {
            Boolean oldState = moduleStates.remove(oldId);
            if (oldState != null) moduleStates.putIfAbsent(newId, oldState);
            if (favoriteModules != null && favoriteModules.remove(oldId)) favoriteModules.add(newId);
            if (recentModules != null) {
                for (int i = 0; i < recentModules.size(); i++) {
                    if (oldId.equals(recentModules.get(i))) recentModules.set(i, newId);
                }
            }
        });
        // Useful, low-noise defaults for the live in-game status panel.
        moduleStates.putIfAbsent("health_hud", true);
        moduleStates.putIfAbsent("coordinates", true);
        moduleStates.putIfAbsent("fps_display", true);
        moduleStates.putIfAbsent("direction_hud", true);
        if (favoriteModules == null) favoriteModules = new LinkedHashSet<>();
        if (recentModules == null) recentModules = new ArrayList<>();
        if (recentModules.size() > 40) recentModules = new ArrayList<>(recentModules.subList(0, 40));
        customBg &= 0xFFFFFF;
        customAccent &= 0xFFFFFF;
        customGradient &= 0xFFFFFF;
        panelX = Float.isNaN(panelX) ? 0.88f : Math.max(0f, Math.min(1f, panelX));
        panelY = Float.isNaN(panelY) ? 0.5f : Math.max(0f, Math.min(1f, panelY));
    }

    private static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    private static float clampFinite(float value, float lo, float hi, float fallback) {
        if (!Float.isFinite(value)) value = fallback;
        return Math.max(lo, Math.min(hi, value));
    }
}
