package dev.nebula.client.visual.sky;

import dev.nebula.client.NebulaClient;
import net.fabricmc.loader.api.FabricLoader;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

/** Filesystem boundary and bundled artwork library for Custom Sky PNG layers. */
public final class CustomSkyAssets {
    public static final long MAX_FILE_BYTES = 32L * 1024L * 1024L;
    public static final int MAX_DIMENSION = 8192;
    public static final long MAX_PIXELS = 16L * 1024L * 1024L;
    private static final String RESOURCE_ROOT = "/assets/nebula/textures/sky/";
    private static final List<String> PRESETS = List.of(
            "cosmic_sunset.png", "milky_way.png", "blue_nebula.png",
            "anime_cumulus.png", "anime_sunset.png", "anime_night.png",
            "anime_galaxy.png", "aurora.png", "black_hole.png", "andromeda.png",
            "cosmic_dust.png", "starfield.png"
    );

    private CustomSkyAssets() {}

    public static Path directory() {
        return FabricLoader.getInstance().getConfigDir().resolve("nebula").resolve("sky");
    }

    public static Path selectedTexture() {
        String name = dev.nebula.client.config.NebulaConfig.get().customSkyTexture;
        if (name == null || name.isBlank()) name = "custom.png";
        try {
            String fileName = Path.of(name).getFileName().toString();
            if (fileName.isBlank()) fileName = "custom.png";
            return directory().resolve(fileName).normalize();
        } catch (java.nio.file.InvalidPathException ignored) {
            return directory().resolve("custom.png");
        }
    }

    public static List<String> presets() { return PRESETS; }

    /**
     * Copies bundled artwork into the user's config folder once. Existing files
     * are deliberately preserved so user edits and custom replacements survive updates.
     */
    public static void initialize() {
        try {
            Files.createDirectories(directory());
            for (String preset : PRESETS) {
                Path destination = directory().resolve(preset);
                if (Files.exists(destination)) continue;
                copyBundledPreset(preset, destination);
            }
            Path selected = selectedTexture();
            if (Files.exists(selected) && !isValidPng(selected)) {
                NebulaClient.LOGGER.warn("Custom Sky image is invalid: {}", selected);
            }
        } catch (IOException e) {
            NebulaClient.LOGGER.warn("Could not prepare Custom Sky asset directory", e);
        }
    }

    private static void copyBundledPreset(String preset, Path destination) throws IOException {
        try (InputStream input = CustomSkyAssets.class.getResourceAsStream(RESOURCE_ROOT + preset)) {
            if (input == null) {
                NebulaClient.LOGGER.warn("Bundled Custom Sky artwork is missing: {}", preset);
                return;
            }
            Path temporary = Files.createTempFile(directory(), "sky-", ".png");
            try {
                Files.copy(input, temporary, StandardCopyOption.REPLACE_EXISTING);
                if (!isValidPng(temporary)) {
                    NebulaClient.LOGGER.warn("Bundled Custom Sky artwork failed PNG validation: {}", preset);
                    return;
                }
                try {
                    Files.move(temporary, destination, StandardCopyOption.ATOMIC_MOVE);
                } catch (java.nio.file.AtomicMoveNotSupportedException ignored) {
                    Files.move(temporary, destination, StandardCopyOption.REPLACE_EXISTING);
                }
            } finally {
                Files.deleteIfExists(temporary);
            }
        }
    }

    public static boolean isValidPng(Path file) {
        try {
            if (file == null || !file.normalize().startsWith(directory().normalize())
                    || !Files.isRegularFile(file) || Files.size(file) <= 0
                    || Files.size(file) > MAX_FILE_BYTES
                    || !file.getFileName().toString().toLowerCase(java.util.Locale.ROOT).endsWith(".png")) return false;
            try (ImageInputStream input = ImageIO.createImageInputStream(file.toFile())) {
                if (input == null) return false;
                var readers = ImageIO.getImageReaders(input);
                if (!readers.hasNext()) return false;
                ImageReader reader = readers.next();
                try {
                    reader.setInput(input, true, true);
                    if (!"png".equalsIgnoreCase(reader.getFormatName())) return false;
                    int width = reader.getWidth(0), height = reader.getHeight(0);
                    return width > 0 && height > 0 && width <= MAX_DIMENSION && height <= MAX_DIMENSION
                            && (long) width * height <= MAX_PIXELS;
                } finally { reader.dispose(); }
            }
        } catch (IOException | RuntimeException e) { return false; }
    }
}
