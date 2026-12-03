package dev.nebula.client.config;

import dev.nebula.client.input.NebulaKeybinds;
import dev.nebula.client.ui.pages.PerformancePage;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/** Full client profiles in {@code config/nebulaclient/profiles}, with JSON import / export support. */
public final class ProfileManager {
    public record Profile(String name, long modified) {}

    private ProfileManager() {}

    private static Path dir() {
        return FabricLoader.getInstance().getConfigDir().resolve("nebulaclient").resolve("profiles");
    }

    /** Keeps letters, digits, space, dash and underscore. Returns "" when nothing usable is left. */
    public static String sanitizeName(String raw) {
        if (raw == null) return "";
        StringBuilder sb = new StringBuilder();
        for (char c : raw.trim().toCharArray()) {
            if (Character.isLetterOrDigit(c) || c == ' ' || c == '-' || c == '_') sb.append(c);
        }
        String s = sb.toString().trim();
        return s.length() > 24 ? s.substring(0, 24).trim() : s;
    }

    private static Path file(String name) {
        return dir().resolve(name + ".json");
    }

    public static List<Profile> list() {
        List<Profile> out = new ArrayList<>();
        Path d = dir();
        if (!Files.isDirectory(d)) return out;
        try (Stream<Path> s = Files.list(d)) {
            s.filter(p -> p.getFileName().toString().endsWith(".json")).forEach(p -> {
                String n = p.getFileName().toString();
                n = n.substring(0, n.length() - 5);
                long t = 0;
                try {
                    FileTime ft = Files.getLastModifiedTime(p);
                    t = ft.toMillis();
                } catch (IOException ignored) {
                }
                out.add(new Profile(n, t));
            });
        } catch (IOException ignored) {
        }
        out.sort(Comparator.comparing(p -> p.name().toLowerCase()));
        return out;
    }

    public static boolean exists(String name) {
        return Files.exists(file(name));
    }

    /** @return null on success, otherwise an error message. */
    public static String save(String rawName) {
        String name = sanitizeName(rawName);
        if (name.isEmpty()) return "Enter a profile name first";
        try {
            Files.createDirectories(dir());
            try (Writer w = Files.newBufferedWriter(file(name), StandardCharsets.UTF_8)) {
                NebulaConfig.gson().toJson(NebulaConfig.get().copy(), w);
            }
            return null;
        } catch (IOException e) {
            return "Could not save: " + e.getMessage();
        }
    }

    public static String load(String name) {
        try (Reader r = Files.newBufferedReader(file(name), StandardCharsets.UTF_8)) {
            NebulaConfig p = NebulaConfig.gson().fromJson(r, NebulaConfig.class);
            if (p == null) return "Profile is empty";
            NebulaConfig.get().applyProfile(p);
            NebulaKeybinds.restoreFromConfig();
            dev.nebula.client.runtime.NebulaAutomation.restoreKeys();
            PerformancePage.applyDistances(NebulaConfig.get());
            NebulaConfig.save();
            return null;
        } catch (Exception e) {
            return "Could not load: " + e.getMessage();
        }
    }

    public static String delete(String name) {
        try {
            Files.deleteIfExists(file(name));
            return null;
        } catch (IOException e) {
            return "Could not delete: " + e.getMessage();
        }
    }


    /** Creates a second saved profile with a new name. */
    public static String duplicate(String sourceName, String rawNewName) {
        String newName = sanitizeName(rawNewName);
        if (newName.isEmpty()) return "Type a name for the duplicate first";
        if (exists(newName)) return "A profile named \"" + newName + "\" already exists";
        if (!exists(sourceName)) return "The source profile no longer exists";
        try {
            Files.createDirectories(dir());
            Files.copy(file(sourceName), file(newName));
            return null;
        } catch (IOException e) {
            return "Could not duplicate: " + e.getMessage();
        }
    }

    /** Exports a profile to config/nebulaclient/exports/<name>.json. */
    public static String exportProfile(String name) {
        if (!exists(name)) return "The profile no longer exists";
        Path exportDir = dir().getParent().resolve("exports");
        try {
            Files.createDirectories(exportDir);
            Files.copy(file(name), exportDir.resolve(name + ".json"), StandardCopyOption.REPLACE_EXISTING);
            return null;
        } catch (IOException e) {
            return "Could not export: " + e.getMessage();
        }
    }

    /** Imports a validated JSON profile from config/nebulaclient/exports/<name>.json. */
    public static String importProfile(String rawName) {
        String name = sanitizeName(rawName);
        if (name.isEmpty()) return "Enter the export name first";
        if (exists(name)) return "A profile named \"" + name + "\" already exists";
        Path source = dir().getParent().resolve("exports").resolve(name + ".json");
        if (!Files.isRegularFile(source)) return "Export not found: config/nebulaclient/exports/" + name + ".json";
        try (Reader reader = Files.newBufferedReader(source, StandardCharsets.UTF_8)) {
            NebulaConfig imported = NebulaConfig.gson().fromJson(reader, NebulaConfig.class);
            if (imported == null) return "The export file is empty";
            imported.sanitize();
            Files.createDirectories(dir());
            try (Writer writer = Files.newBufferedWriter(file(name), StandardCharsets.UTF_8)) {
                NebulaConfig.gson().toJson(imported, writer);
            }
            return null;
        } catch (Exception e) {
            return "Could not import: " + e.getMessage();
        }
    }

    public static String rename(String oldName, String rawNewName) {
        String n = sanitizeName(rawNewName);
        if (n.isEmpty()) return "Type the new name in the field first";
        if (n.equals(oldName)) return "That is already the name";
        if (exists(n)) return "A profile named \"" + n + "\" already exists";
        try {
            Files.move(file(oldName), file(n), StandardCopyOption.ATOMIC_MOVE);
            return null;
        } catch (java.nio.file.AtomicMoveNotSupportedException e) {
            try {
                Files.move(file(oldName), file(n));
                return null;
            } catch (IOException fallback) {
                return "Could not rename: " + fallback.getMessage();
            }
        } catch (IOException e) {
            return "Could not rename: " + e.getMessage();
        }
    }
}
