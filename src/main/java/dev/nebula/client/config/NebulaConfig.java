package dev.nebula.client.config;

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
    public boolean cosmeticsEnabled = true;
    public boolean customSkyEnabled = true;
    public boolean shockwaveEnabled = true;
    public boolean fallingStarsEnabled = true;
    public boolean cyberspaceEnabled = false;
    public boolean cosmeticTrailEnabled = false;
    public String cosmeticTrailShape = "SPIRAL";
    public String cosmeticTrailCustom = "0,0;0.5,0.5;-0.5,1;0,1.5";
    public int cosmeticTrailColor = 0x8B5CF6;
    public String cosmeticTrailColorMode = "NEBULA";
    public int customSkyGradientTop = 0xFFFFFF;
    public int customSkyGradientBottom = 0xFFFFFF;
    public int cyberspaceGradientTop = 0xFFFFFF;
    public int cyberspaceGradientBottom = 0xFFFFFF;

    // ---- Shockwave tuning ----
    public int shockwaveRadius = 5;          // 1..5 blocks
    public int shockwaveLiftHeight = 4;      // 1..4 blocks
    public int shockwaveSpeed = 2;           // 1..5 ticks between wave steps
    public int shockwaveBlockLimit = 100;    // 10..100 blocks
    public int shockwaveIntensity = 3;
    public int shockwaveDebrisAmount = 18;
    public int shockwaveDebrisSize = 2;
    public int shockwaveDebrisForce = 3;
    public int shockwaveFractureColor = 0xF53DFF;
    public String shockwaveColorMode = "NEBULA";
    public boolean shockwaveSound = true;
    public boolean shockwaveFractures = true;
    public boolean shockwaveBlockLift = true;
    public boolean shockwaveDebris = true;
    public boolean shockwaveImpact = true;   // landing impact particles

    // ---- Custom Sky style + Falling Stars tuning ----
    /** IMAGE = PNG tinted by the gradient, GRADIENT = custom top/bottom colours only, NEBULA = built-in gradient. */
    public String customSkyStyle = "IMAGE";
    public int fallingStarsSpeed = 3;        // 1..5
    public int fallingStarsSize = 2;         // 1..5
    public int fallingStarsDensity = 2;      // 1..5
    public int fallingStarsLifetime = 3;     // 1..5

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
        cosmeticsEnabled = d.cosmeticsEnabled;
        customSkyEnabled = d.customSkyEnabled;
        shockwaveEnabled = d.shockwaveEnabled;
        fallingStarsEnabled = d.fallingStarsEnabled;
        cyberspaceEnabled = d.cyberspaceEnabled;
        cosmeticTrailEnabled = d.cosmeticTrailEnabled;
        cosmeticTrailShape = d.cosmeticTrailShape;
        cosmeticTrailCustom = d.cosmeticTrailCustom;
        cosmeticTrailColor = d.cosmeticTrailColor;
        cosmeticTrailColorMode = d.cosmeticTrailColorMode;
        customSkyGradientTop = d.customSkyGradientTop;
        customSkyGradientBottom = d.customSkyGradientBottom;
        cyberspaceGradientTop = d.cyberspaceGradientTop;
        cyberspaceGradientBottom = d.cyberspaceGradientBottom;
        shockwaveRadius = d.shockwaveRadius;
        shockwaveLiftHeight = d.shockwaveLiftHeight;
        shockwaveSpeed = d.shockwaveSpeed;
        shockwaveBlockLimit = d.shockwaveBlockLimit;
        shockwaveIntensity = d.shockwaveIntensity;
        shockwaveDebrisAmount = d.shockwaveDebrisAmount;
        shockwaveDebrisSize = d.shockwaveDebrisSize;
        shockwaveDebrisForce = d.shockwaveDebrisForce;
        shockwaveFractureColor = d.shockwaveFractureColor;
        shockwaveColorMode = d.shockwaveColorMode;
        shockwaveSound = d.shockwaveSound;
        shockwaveFractures = d.shockwaveFractures;
        shockwaveBlockLift = d.shockwaveBlockLift;
        shockwaveDebris = d.shockwaveDebris;
        shockwaveImpact = d.shockwaveImpact;
        customSkyStyle = d.customSkyStyle;
        fallingStarsSpeed = d.fallingStarsSpeed;
        fallingStarsSize = d.fallingStarsSize;
        fallingStarsDensity = d.fallingStarsDensity;
        fallingStarsLifetime = d.fallingStarsLifetime;
        serverAllowlist = new ArrayList<>();
        pvpOptions = new LinkedHashMap<>();
        triggerDelay = d.triggerDelay;
        triggerMaxDistance = d.triggerMaxDistance;
        triggerPlayers = d.triggerPlayers;
        triggerOnlyWeapon = d.triggerOnlyWeapon;
        triggerFriends = new ArrayList<>();
        macroStepDelay = d.macroStepDelay;
        farmRadius = d.farmRadius;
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
        cosmeticsEnabled = p.cosmeticsEnabled;
        customSkyEnabled = p.customSkyEnabled;
        shockwaveEnabled = p.shockwaveEnabled;
        fallingStarsEnabled = p.fallingStarsEnabled;
        cyberspaceEnabled = p.cyberspaceEnabled;
        cosmeticTrailEnabled = p.cosmeticTrailEnabled;
        cosmeticTrailShape = p.cosmeticTrailShape;
        cosmeticTrailCustom = p.cosmeticTrailCustom;
        cosmeticTrailColor = p.cosmeticTrailColor;
        cosmeticTrailColorMode = p.cosmeticTrailColorMode;
        customSkyGradientTop = p.customSkyGradientTop;
        customSkyGradientBottom = p.customSkyGradientBottom;
        cyberspaceGradientTop = p.cyberspaceGradientTop;
        cyberspaceGradientBottom = p.cyberspaceGradientBottom;
        shockwaveRadius = p.shockwaveRadius;
        shockwaveLiftHeight = p.shockwaveLiftHeight;
        shockwaveSpeed = p.shockwaveSpeed;
        shockwaveBlockLimit = p.shockwaveBlockLimit;
        shockwaveIntensity = p.shockwaveIntensity;
        shockwaveDebrisAmount = p.shockwaveDebrisAmount;
        shockwaveDebrisSize = p.shockwaveDebrisSize;
        shockwaveDebrisForce = p.shockwaveDebrisForce;
        shockwaveFractureColor = p.shockwaveFractureColor;
        shockwaveColorMode = p.shockwaveColorMode;
        shockwaveSound = p.shockwaveSound;
        shockwaveFractures = p.shockwaveFractures;
        shockwaveBlockLift = p.shockwaveBlockLift;
        shockwaveDebris = p.shockwaveDebris;
        shockwaveImpact = p.shockwaveImpact;
        customSkyStyle = p.customSkyStyle;
        fallingStarsSpeed = p.fallingStarsSpeed;
        fallingStarsSize = p.fallingStarsSize;
        fallingStarsDensity = p.fallingStarsDensity;
        fallingStarsLifetime = p.fallingStarsLifetime;
        serverAllowlist = p.serverAllowlist == null ? new ArrayList<>() : new ArrayList<>(p.serverAllowlist);
        pvpOptions = p.pvpOptions == null ? new LinkedHashMap<>() : new LinkedHashMap<>(p.pvpOptions);
        triggerDelay = p.triggerDelay;
        triggerMaxDistance = p.triggerMaxDistance;
        triggerPlayers = p.triggerPlayers;
        triggerOnlyWeapon = p.triggerOnlyWeapon;
        triggerFriends = p.triggerFriends == null ? new ArrayList<>() : new ArrayList<>(p.triggerFriends);
        macroStepDelay = p.macroStepDelay;
        farmRadius = p.farmRadius;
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
        if (theme == null) theme = "nebula_aurora";
        if (font == null) font = "inter";
        if (language == null || !dev.nebula.client.ui.LanguageManager.isSupported(language)) language = "en_us";
        if (openKey == null) openKey = "key.keyboard.f12";
        if (lastPage == null) lastPage = "MAIN_MENU";
        glow = clamp(glow, 0, 100);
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
        miningSearchRadius = clamp(miningSearchRadius, 8, 24);
        miningOres &= 0xFF;
        miningDirection = clamp(miningDirection, 0, 3);
        miningMinHealth = clamp(miningMinHealth, 2, 19);
        miningMinDurability = clamp(miningMinDurability, 5, 100);
        shockwaveRadius = clamp(shockwaveRadius, 1, 5);
        fallingStarsSpeed = clamp(fallingStarsSpeed, 1, 5);
        fallingStarsSize = clamp(fallingStarsSize, 1, 5);
        fallingStarsDensity = clamp(fallingStarsDensity, 1, 5);
        fallingStarsLifetime = clamp(fallingStarsLifetime, 1, 5);
        if (customSkyStyle == null || !java.util.Set.of("IMAGE", "GRADIENT", "NEBULA").contains(customSkyStyle)) customSkyStyle = "IMAGE";
        shockwaveLiftHeight = clamp(shockwaveLiftHeight, 1, 4);
        shockwaveSpeed = clamp(shockwaveSpeed, 1, 5);
        shockwaveBlockLimit = clamp(shockwaveBlockLimit, 10, 100);
        shockwaveIntensity = clamp(shockwaveIntensity, 1, 5);
        shockwaveDebrisAmount = clamp(shockwaveDebrisAmount, 0, 50);
        shockwaveDebrisSize = clamp(shockwaveDebrisSize, 1, 5);
        shockwaveDebrisForce = clamp(shockwaveDebrisForce, 1, 5);
        shockwaveFractureColor &= 0xFFFFFF;
        if (shockwaveColorMode == null || !java.util.Set.of("CUSTOM", "RGB", "NEBULA", "RAINBOW").contains(shockwaveColorMode)) shockwaveColorMode = "NEBULA";
        if (moduleKeys == null) moduleKeys = new LinkedHashMap<>();
        if (performancePreset == null) performancePreset = "Custom";
        if (moduleStates == null) moduleStates = new LinkedHashMap<>();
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
        customSkyGradientTop &= 0xFFFFFF;
        customSkyGradientBottom &= 0xFFFFFF;
        cyberspaceGradientTop &= 0xFFFFFF;
        cyberspaceGradientBottom &= 0xFFFFFF;
        cosmeticTrailColor &= 0xFFFFFF;
        if (cosmeticTrailColorMode == null || !java.util.Set.of("CUSTOM", "RGB", "NEBULA", "RAINBOW").contains(cosmeticTrailColorMode)) cosmeticTrailColorMode = "NEBULA";
        if (cosmeticTrailShape == null || !java.util.Set.of("SPIRAL", "RING", "WINGS", "HEART", "CUSTOM").contains(cosmeticTrailShape)) cosmeticTrailShape = "SPIRAL";
        if (cosmeticTrailCustom == null || cosmeticTrailCustom.length() > 512) cosmeticTrailCustom = "0,0;0.5,0.5;-0.5,1;0,1.5";
        panelX = Float.isNaN(panelX) ? 0.88f : Math.max(0f, Math.min(1f, panelX));
        panelY = Float.isNaN(panelY) ? 0.5f : Math.max(0f, Math.min(1f, panelY));
    }

    private static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
