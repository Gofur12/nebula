package dev.nebula.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.nebula.client.NebulaClient;
import dev.nebula.client.font.NebulaFont;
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

    public boolean faPlayerEnabled = false;

    // Independent Music lyric highlight, separate from the client theme.
    public boolean musicLyricCustomColor = false;
    public int musicLyricHue = 280;

    // ---- theme ----
    public String theme = "nebula_aurora";
    public int customBg = 0x120A26;
    public int customAccent = 0xA855F7;
    public int customGradient = 0x4C1D95;
    public boolean glowEnabled = false;
    public int glow = 70;              // 0..100

    // ---- font ----
    public String font = "nebula_modern";
    /** UI language is a client preference and is intentionally not copied from profiles. */
    public String language = "en_us";

    // ---- liquid glass ----
    public boolean liquidGlass = false;
    public boolean liquidBackdrop = false;
    public int blur = 60;              // 0..100
    public int transparency = 55;      // 0..100
    public int glassStrength = 60;     // 0..100
    public int glassChromatic = 48;    // 0..100
    public int glassDistortion = 36;   // 0..100
    public boolean roundedSliders = false;
    /** Shared component corner radius: 0 = square, 100 = fully rounded. */
    public int uiRoundness = 62; // 0..100

    // ---- interface ----
    public int uiScale = 100;          // 60..140 (%)
    public boolean animations = false;
    public boolean spatialGui = false;
    public int spatialScale = 100;     // 50..150 (%) ukuran panel spatial
    public int quality = 1;            // 0 low, 1 medium, 2 high (decorative effects)
    public boolean nebulaTitle = false;   // replace Minecraft's title screen
    public boolean menuSkin = false;      // Nebula background + buttons on Minecraft menus
    public boolean inventorySkinEnabled = false;
    /** 1 = Crystal Wave, 2 = Aurora Bar. */
    public int inventorySkinStyle = 1;
    public boolean sound = false;
    public int soundVolume = 60;       // 0..100
    public int animSpeed = 100;        // 50..200 (%)
    public boolean adaptiveUi = false;   // lower decorative quality when frame time exceeds target
    public int targetUiFps = 90;
    public boolean glossyEnabled = false;
    public boolean autoSave = false;
    public boolean moduleNotifications = false;
    public boolean moduleSounds = false;

    // ---- module registry (UI state; gameplay hooks are registered separately) ----
    public Map<String, Boolean> moduleStates = new LinkedHashMap<>();
    public Set<String> favoriteModules = new LinkedHashSet<>();
    public List<String> recentModules = new ArrayList<>();
    public String performancePreset = "Custom";
    public boolean perfAuto = false;
    public int perfMobDistance = 0;     // blok, 0 = tidak dibatasi
    public int perfDecorDistance = 0;
    public int perfParticleLimit = 0;   // per tick, 0 = tidak dibatasi
    public boolean perfCosmeticLite = false;
    public int perfSavedFpsLimit = -1;  // batas FPS asli dari versi yang sempat mengunci FPS
    public String perfBackup = "";      // setelan sebelum preset dipasang
    public int renderDistance = 3;
    public int simulationDistance = 5;
    public int crosshairSize = 100;
    public int crosshairThickness = 2;
    public int crosshairColor = 0xFFFFFF;
    public int nametagDistance = 64;
    public boolean hudEnabled = false;
    public boolean hudBackground = false;
    public int hudScale = 100;
    public int hudTransparency = 75;
    public int hudTextColor = 0xF1F3FF;
    public int hudAccentColor = 0xA78BFA;
    public int hudX = 12;
    public int hudY = 42;
    public int hitColor = 0xFF5D86;
    public int blockOutlineColor = 0xA78BFA;
    public int containerHighlightColor = 0xA78BFA;
    public boolean starterKitEnabled = false;
    /** Local single-player profile toggle only; this is not an authenticated paid entitlement. */
    public boolean starterKitPremiumLocal = false;
    public boolean survivalFlight = false;
    public boolean runFast = false;

    // ---- Cyberspace visual module ----
    public boolean cyberspaceEnabled = false;
    public boolean cyberspaceGroundEnabled = false;
    public boolean cyberspaceSkyEnabled = false;
    public boolean cyberspaceAtmosphereEnabled = false;
    public boolean cyberspaceCircuitEnabled = false;
    public boolean cyberspaceEnergyEnabled = false;
    public boolean cyberspaceScanEnabled = false;
    public boolean cyberspaceHologramEnabled = false;
    public int cyberspaceHologramOpacity = 82; // 0..100 percent
    public int cyberspacePlayerSkinOpacity = 100; // 0..100 percent; vanilla player skin
    public int cyberspaceAnimationSpeed = 100; // 25..200 percent
    public int cyberspaceGlowIntensity = 70;   // 0..100
    public int cyberspaceEffectDensity = 65;    // 25..100
    public int cyberspaceFogIntensity = 70;     // 0..100


    // ---- Animated title panorama ----
    public int animatedPanoramaFps = 6;       // 1..12 frames per second
    public int animatedPanoramaPanSpeed = 3;  // 0..20 degrees per second
    public int animatedPanoramaZoom = 100;    // 80..160 percent

    // ---- Shockwave tuning ----

    // ---- Custom Sky ----
    public boolean customSkyEnabled = false;
    public boolean customSky3dLayersEnabled = false;
    public int customSky3dBrightness = 100; // 0..150 percent
    public int customSky3dSpeed = 100; // 0..300 percent
    public boolean customSky3dHideVanilla = false;
    public String customSkyPreset = "cosmic_sunset";
    public String customSkyTexture = "custom.png";
    public boolean customSkyPngEnabled = false;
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
    public boolean customSkyGradientEnabled = false;
    public boolean customSkyMilkyWay = false;
    public boolean customSkyClouds = false;
    public boolean customSkyStars = false;
    public boolean customSkyAurora = false;
    public boolean customSkyComets = false;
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
    public boolean farmEffects = true;
    public int farmRadius = 6;              // 5..50 blocks scanned around the player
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

    /** Master switch for the cosmetic module. Cosmetic data itself lives in config/nebulaclient/cosmetics/. */
    public boolean cosmeticsEnabled = false;
    public boolean animeSkyEnabled = false;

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

    private static final java.util.concurrent.ExecutorService WRITER =
            java.util.concurrent.Executors.newSingleThreadExecutor(task -> {
                Thread thread = new Thread(task, "Nebula config writer");
                thread.setDaemon(true);
                return thread;
            });
    private static volatile String lastSaved = "";

    /** Menulis file di thread lain, dan hanya kalau isinya berubah, supaya game tidak patah-patah. */
    public static synchronized void save() {
        instance.sanitize();
        String json = GSON.toJson(instance);
        if (json.equals(lastSaved)) return;
        lastSaved = json;
        Path p = path();
        WRITER.execute(() -> write(p, json));
    }

    /** Menunggu tulisan yang masih antre; dipakai saat game ditutup. */
    public static void flush() {
        try {
            WRITER.submit(() -> {}).get(3, java.util.concurrent.TimeUnit.SECONDS);
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
        } catch (java.util.concurrent.ExecutionException | java.util.concurrent.TimeoutException error) {
            NebulaClient.LOGGER.warn("Config belum selesai ditulis", error);
        }
    }

    private static void write(Path p, String json) {
        try {
            Files.createDirectories(p.getParent());
            Path tmp = p.resolveSibling(p.getFileName() + ".tmp");
            Files.writeString(tmp, json, StandardCharsets.UTF_8);
            try {
                Files.move(tmp, p, java.nio.file.StandardCopyOption.REPLACE_EXISTING,
                        java.nio.file.StandardCopyOption.ATOMIC_MOVE);
            } catch (java.nio.file.AtomicMoveNotSupportedException ignored) {
                Files.move(tmp, p, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            lastSaved = "";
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
        liquidBackdrop = d.liquidBackdrop;
        blur = d.blur;
        transparency = d.transparency;
        glassStrength = d.glassStrength;
        glassChromatic = d.glassChromatic;
        glassDistortion = d.glassDistortion;
        roundedSliders = d.roundedSliders;
        uiRoundness = d.uiRoundness;
        uiScale = d.uiScale;
        spatialScale = d.spatialScale;
        animations = d.animations;
        quality = d.quality;
        nebulaTitle = d.nebulaTitle;
        menuSkin = d.menuSkin;
        inventorySkinEnabled = d.inventorySkinEnabled;
        inventorySkinStyle = d.inventorySkinStyle;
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
        perfAuto = d.perfAuto;
        perfMobDistance = d.perfMobDistance;
        perfDecorDistance = d.perfDecorDistance;
        perfParticleLimit = d.perfParticleLimit;
        perfCosmeticLite = d.perfCosmeticLite;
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
        animatedPanoramaFps = d.animatedPanoramaFps;
        animatedPanoramaPanSpeed = d.animatedPanoramaPanSpeed;
        animatedPanoramaZoom = d.animatedPanoramaZoom;
        customSkyEnabled = d.customSkyEnabled;
        customSky3dLayersEnabled = d.customSky3dLayersEnabled;
        customSky3dBrightness = d.customSky3dBrightness;
        customSky3dSpeed = d.customSky3dSpeed;
        customSky3dHideVanilla = d.customSky3dHideVanilla;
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
        liquidBackdrop = p.liquidBackdrop;
        blur = p.blur;
        transparency = p.transparency;
        glassStrength = p.glassStrength;
        glassChromatic = p.glassChromatic;
        glassDistortion = p.glassDistortion;
        roundedSliders = p.roundedSliders;
        uiRoundness = p.uiRoundness;
        uiScale = p.uiScale;
        spatialScale = p.spatialScale;
        animations = p.animations;
        quality = p.quality;
        nebulaTitle = p.nebulaTitle;
        menuSkin = p.menuSkin;
        inventorySkinEnabled = p.inventorySkinEnabled;
        inventorySkinStyle = p.inventorySkinStyle;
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
        animatedPanoramaFps = p.animatedPanoramaFps;
        animatedPanoramaPanSpeed = p.animatedPanoramaPanSpeed;
        animatedPanoramaZoom = p.animatedPanoramaZoom;
        customSkyEnabled = p.customSkyEnabled;
        customSky3dLayersEnabled = p.customSky3dLayersEnabled;
        customSky3dBrightness = p.customSky3dBrightness;
        customSky3dSpeed = p.customSky3dSpeed;
        customSky3dHideVanilla = p.customSky3dHideVanilla;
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
        if (theme == null) theme = "nebula_aurora";
        if (font == null || java.util.Arrays.stream(NebulaFont.values()).noneMatch(available -> available.id.equals(font))) font = "nebula_modern";
        if (language == null || !dev.nebula.client.ui.LanguageManager.isSupported(language)) language = "en_us";
        if (openKey == null) openKey = "key.keyboard.f12";
        if (lastPage == null) lastPage = "MAIN_MENU";
        glow = clamp(glow, 0, 100);
        spatialScale = clamp(spatialScale, 50, 150);
        cyberspaceAnimationSpeed = clamp(cyberspaceAnimationSpeed, 25, 200);
        cyberspaceGlowIntensity = clamp(cyberspaceGlowIntensity, 0, 100);
        cyberspaceEffectDensity = clamp(cyberspaceEffectDensity, 25, 100);
        cyberspaceFogIntensity = clamp(cyberspaceFogIntensity, 0, 100);
        animatedPanoramaFps = clamp(animatedPanoramaFps, 1, 12);
        animatedPanoramaPanSpeed = clamp(animatedPanoramaPanSpeed, 0, 20);
        animatedPanoramaZoom = clamp(animatedPanoramaZoom, 80, 160);
        cyberspaceHologramOpacity = clamp(cyberspaceHologramOpacity, 0, 100);
        cyberspacePlayerSkinOpacity = clamp(cyberspacePlayerSkinOpacity, 0, 100);
        customSky3dBrightness = clamp(customSky3dBrightness, 0, 150);
        customSky3dSpeed = clamp(customSky3dSpeed, 0, 300);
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
        uiRoundness = clamp(uiRoundness, 0, 100);
        inventorySkinStyle = clamp(inventorySkinStyle, 1, 2);
        blur = clamp(blur, 0, 100);
        transparency = clamp(transparency, 0, 100);
        glassStrength = clamp(glassStrength, 0, 100);
        glassChromatic = clamp(glassChromatic, 0, 100);
        glassDistortion = clamp(glassDistortion, 0, 100);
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
        farmRadius = clamp(farmRadius, 5, 50);
        farmCrops &= 0xF;
        miningSearchRadius = clamp(miningSearchRadius, 8, 24);
        miningOres &= 0xFF;
        miningDirection = clamp(miningDirection, 0, 3);
        miningMinHealth = clamp(miningMinHealth, 2, 19);
        miningMinDurability = clamp(miningMinDurability, 5, 100);
        if (moduleKeys == null) moduleKeys = new LinkedHashMap<>();
        if (performancePreset == null) performancePreset = "Custom";
        if (perfBackup == null) perfBackup = "";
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
        moduleStates.putIfAbsent("health_hud", false);
        moduleStates.putIfAbsent("coordinates", false);
        moduleStates.putIfAbsent("fps_display", false);
        moduleStates.putIfAbsent("direction_hud", false);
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
