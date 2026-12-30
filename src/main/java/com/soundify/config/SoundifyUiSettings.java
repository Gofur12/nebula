package com.soundify.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

/** Local UI sound preference; independent of the AI component. */
public final class SoundifyUiSettings {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("nebula-soundify.properties");
    private static volatile boolean enabled = load();
    private static volatile boolean combatEnabled = loadCombat();

    private static volatile int master = loadLevel("masterVolume");
    private static volatile int uiVolume = loadLevel("uiVolume");
    private static volatile int combatVolume = loadLevel("combatVolume");
    private static volatile int movementVolume = loadLevel("movementVolume");
    private static volatile int inventoryVolume = loadLevel("inventoryVolume");
    private static volatile int pitchPercent = loadPitch();
    private static volatile boolean inventoryEnabled = loadFlag("inventorySounds");
    private SoundifyUiSettings() {}
    private static Properties read() {
        Properties p = new Properties();
        if (Files.isRegularFile(FILE)) try (InputStream in = Files.newInputStream(FILE)) { p.load(in); }
        catch (IOException | IllegalArgumentException ignored) {}
        return p;
    }
    private static int loadLevel(String key) {
        try { return Math.max(0, Math.min(100, Integer.parseInt(read().getProperty(key, "100")))); }
        catch (NumberFormatException e) { return 100; }
    }
    private static boolean loadFlag(String key) { return Boolean.parseBoolean(read().getProperty(key, "true")); }
    public static boolean premiumControls() { return dev.nebula.client.runtime.PremiumLicense.isActive(); }
    public static int level(String key) {
        if (!premiumControls() && !key.equals("masterVolume")) return 100;
        return switch (key) {
            case "masterVolume" -> master;
            case "uiVolume" -> uiVolume;
            case "combatVolume" -> combatVolume;
            case "movementVolume" -> movementVolume;
            case "inventoryVolume" -> inventoryVolume;
            default -> 100;
        };
    }
    public static synchronized void setLevel(String key, int value) {
        int v = Math.max(0, Math.min(100, value));
        switch (key) {
            case "masterVolume" -> master = v;
            case "uiVolume" -> uiVolume = v;
            case "combatVolume" -> combatVolume = v;
            case "movementVolume" -> movementVolume = v;
            case "inventoryVolume" -> inventoryVolume = v;
            default -> { return; }
        }
        saveValue(key, Integer.toString(v));
    }
    private static final Properties soundLevels = read();
    /** Per-event gain and pitch, independent of category sliders. */
    public static int soundVolume(String id) { if (!premiumControls()) return 100; return soundLevel("volume.", id, 0, 100); }
    public static int soundPitch(String id) { if (!premiumControls()) return id.equals("run") ? 80 : 100; return soundLevel("pitch.", id, 50, 150); }
    private static int soundLevel(String prefix, String id, int min, int max) {
        try { return Math.max(min, Math.min(max, Integer.parseInt(soundLevels.getProperty(prefix + id, prefix.equals("pitch.") && id.equals("run") ? "80" : "100")))); }
        catch (NumberFormatException e) { return 100; }
    }
    public static synchronized void setSoundVolume(String id, int value) {
        saveValue("volume." + id, Integer.toString(Math.max(0, Math.min(100, value))));
    }
    public static synchronized void setSoundPitch(String id, int value) {
        saveValue("pitch." + id, Integer.toString(Math.max(50, Math.min(150, value))));
    }
    private static int loadPitch() {
        try { return Math.max(50, Math.min(150, Integer.parseInt(read().getProperty("pitchPercent", "100")))); }
        catch (NumberFormatException e) { return 100; }
    }
    public static int pitchPercent() { return premiumControls() ? pitchPercent : 100; }
    public static synchronized void setPitchPercent(int value) {
        pitchPercent = Math.max(50, Math.min(150, value));
        saveValue("pitchPercent", Integer.toString(pitchPercent));
    }
    public static boolean inventoryEnabled() { return enabled && inventoryEnabled; }
    public static boolean inventorySelected() { return inventoryEnabled; }
    public static boolean combatSelected() { return combatEnabled; }
    public static synchronized void setInventoryEnabled(boolean v) {
        inventoryEnabled = v; save("inventorySounds", v);
    }
    public static float gain(String key) { return master / 100f * level(key) / 100f; }
    private static boolean load() {
        if (!Files.isRegularFile(FILE)) return false;
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(FILE)) {
            p.load(in);
            return Boolean.parseBoolean(p.getProperty("uiSounds", "false"));
        } catch (IOException | IllegalArgumentException e) {
            return false;
        }
    }
    private static boolean loadCombat() {
        Properties p = new Properties();
        if (!Files.isRegularFile(FILE)) return true;
        try (InputStream in = Files.newInputStream(FILE)) {
            p.load(in);
            return Boolean.parseBoolean(p.getProperty("combatSounds", "true"));
        } catch (IOException | IllegalArgumentException e) { return false; }
    }
    public static boolean combatEnabled() { return enabled && combatEnabled; }
    public static synchronized void setCombatEnabled(boolean value) {
        combatEnabled = value;
        save("combatSounds", value);
    }
    public static boolean enabled() { return enabled; }
    /** Master switch: off leaves vanilla sounds untouched. */
    public static boolean active() { return enabled; }
    public static synchronized void setEnabled(boolean value) {
        enabled = value;
        save("uiSounds", value);
    }
    private static void save(String key, boolean value) {
        saveValue(key, Boolean.toString(value));
    }
    private static boolean dirty;
    private static long changedAt;
    private static synchronized void saveValue(String key, String value) {
        soundLevels.setProperty(key, value);
        dirty = true;
        changedAt = System.currentTimeMillis();
    }
    /** Menulis setelah slider berhenti digeser, bukan di setiap frame. */
    public static synchronized void flushIfIdle() {
        if (dirty && System.currentTimeMillis() - changedAt >= 500) flush();
    }
    public static synchronized void flush() {
        if (!dirty) return;
        Properties p = new Properties();
        if (Files.isRegularFile(FILE)) {
            try (InputStream in = Files.newInputStream(FILE)) { p.load(in); }
            catch (IOException | IllegalArgumentException e) {
                System.getLogger("Nebula Soundify").log(System.Logger.Level.WARNING, "Could not read existing settings", e);
                return;
            }
        }
        p.putAll(soundLevels);
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream out = Files.newOutputStream(FILE)) { p.store(out, "Nebula Soundify"); }
            dirty = false;
        } catch (IOException e) {
            System.getLogger("Nebula Soundify").log(System.Logger.Level.WARNING, "Could not save UI sound setting", e);
        }
    }
}
