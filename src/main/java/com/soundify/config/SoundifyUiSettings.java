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

    private SoundifyUiSettings() {}
    private static boolean load() {
        if (!Files.isRegularFile(FILE)) return true;
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(FILE)) {
            p.load(in);
            return Boolean.parseBoolean(p.getProperty("uiSounds", "true"));
        } catch (IOException | IllegalArgumentException e) {
            return true;
        }
    }
    public static boolean enabled() { return enabled; }
    public static synchronized void setEnabled(boolean value) {
        enabled = value;
        Properties p = new Properties();
        if (Files.isRegularFile(FILE)) {
            try (InputStream in = Files.newInputStream(FILE)) { p.load(in); }
            catch (IOException | IllegalArgumentException e) {
                System.getLogger("Nebula Soundify").log(System.Logger.Level.WARNING, "Could not read existing settings", e);
                return;
            }
        }
        p.setProperty("uiSounds", Boolean.toString(value));
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream out = Files.newOutputStream(FILE)) { p.store(out, "Nebula Soundify"); }
        } catch (IOException e) {
            System.getLogger("Nebula Soundify").log(System.Logger.Level.WARNING, "Could not save UI sound setting", e);
        }
    }
}
