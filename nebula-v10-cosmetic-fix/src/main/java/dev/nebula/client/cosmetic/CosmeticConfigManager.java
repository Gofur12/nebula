package dev.nebula.client.cosmetic;

import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.config.ProfileManager;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/**
 * Disk side of the cosmetic configs, in {@code config/nebulaclient/cosmetics/}:
 * {@code configs/<name>.json} for named saves and {@code active.json} for the applied state.
 * Writes go through a temp file + move, reads are size-limited and validated. Only these JSON files
 * are ever touched; cosmetic model files are never deleted or modified.
 */
public final class CosmeticConfigManager {
    public record Saved(String name, long modified) {}

    public record Loaded(CosmeticConfig config, String error) {}

    private static final long MAX_BYTES = 1024 * 1024;

    private CosmeticConfigManager() {}

    private static Path root() {
        return FabricLoader.getInstance().getConfigDir().resolve("nebulaclient").resolve("cosmetics");
    }

    private static Path configDir() {
        return root().resolve("configs");
    }

    private static Path file(String name) {
        return configDir().resolve(name + ".json");
    }

    public static String sanitizeName(String raw) {
        return ProfileManager.sanitizeName(raw);
    }

    public static List<Saved> list() {
        List<Saved> out = new ArrayList<>();
        Path d = configDir();
        if (!Files.isDirectory(d)) return out;
        try (Stream<Path> s = Files.list(d)) {
            s.filter(p -> p.getFileName().toString().endsWith(".json")).forEach(p -> {
                String n = p.getFileName().toString();
                n = n.substring(0, n.length() - 5);
                long t = 0;
                try {
                    t = Files.getLastModifiedTime(p).toMillis();
                } catch (IOException ignored) {
                }
                out.add(new Saved(n, t));
            });
        } catch (IOException ignored) {
        }
        out.sort(Comparator.comparing(s -> s.name().toLowerCase()));
        return out;
    }

    /** @return null on success, otherwise an error message. */
    public static String save(String rawName, CosmeticConfig cfg) {
        String name = sanitizeName(rawName);
        if (name.isEmpty()) return "Enter a config name first";
        try {
            write(file(name), cfg);
            return null;
        } catch (IOException e) {
            return "Could not save: " + e.getMessage();
        }
    }

    public static Loaded load(String name) {
        return read(file(sanitizeName(name)));
    }

    /** Deletes one saved config file. Never touches cosmetic model files. */
    public static String delete(String name) {
        String n = sanitizeName(name);
        if (n.isEmpty()) return "Invalid config name";
        try {
            Files.deleteIfExists(file(n));
            return null;
        } catch (IOException e) {
            return "Could not delete: " + e.getMessage();
        }
    }

    public static Loaded loadActive() {
        Path p = root().resolve("active.json");
        return Files.isRegularFile(p) ? read(p) : new Loaded(null, null);
    }

    public static String saveActive(CosmeticConfig cfg) {
        try {
            write(root().resolve("active.json"), cfg);
            return null;
        } catch (IOException e) {
            return "Could not save: " + e.getMessage();
        }
    }

    private static void write(Path target, CosmeticConfig cfg) throws IOException {
        Files.createDirectories(target.getParent());
        Path tmp = target.resolveSibling(target.getFileName() + ".tmp");
        try (Writer w = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
            NebulaConfig.gson().toJson(cfg, w);
        }
        try {
            Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static Loaded read(Path p) {
        try {
            if (!Files.isRegularFile(p)) return new Loaded(null, "Config not found");
            if (Files.size(p) > MAX_BYTES) return new Loaded(null, "Config file is too large");
            try (Reader r = Files.newBufferedReader(p, StandardCharsets.UTF_8)) {
                CosmeticConfig c = NebulaConfig.gson().fromJson(r, CosmeticConfig.class);
                if (c == null) return new Loaded(null, "Config is empty");
                return new Loaded(c, null);
            }
        } catch (Exception e) {
            NebulaClient.LOGGER.warn("Could not read cosmetic config {}", p, e);
            return new Loaded(null, "Could not load: " + e.getMessage());
        }
    }
}
