package dev.nebula.client.visual.sky;

import dev.nebula.client.NebulaClient;
import net.fabricmc.loader.api.FabricLoader;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Filesystem boundary for Custom Sky image assets.
 *
 * This class deliberately validates assets without creating GPU objects. GPU texture
 * creation belongs on the render thread and is added by the sky-pass integration.
 */
public final class CustomSkyAssets {
    public static final long MAX_FILE_BYTES = 32L * 1024L * 1024L;
    public static final int MAX_DIMENSION = 8192;
    private static final List<String> PRESETS = List.of(
            "cosmic_sunset", "milky_way", "blue_nebula"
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

    public static List<String> presets() {
        return PRESETS;
    }

    public static void initialize() {
        try {
            Files.createDirectories(directory());
            Path selected = selectedTexture();
            if (Files.exists(selected) && !isValidPng(selected)) {
                NebulaClient.LOGGER.warn("Custom Sky image is invalid: {}", selected);
            }
        } catch (IOException e) {
            NebulaClient.LOGGER.warn("Could not prepare Custom Sky asset directory", e);
        }
    }

    /**
     * Validates a real PNG by signature/decoder, dimensions and file size.
     * Returns false for missing, corrupt, unsupported or oversized files.
     */
    public static boolean isValidPng(Path file) {
        try {
            if (file == null || !file.normalize().startsWith(directory().normalize())
                    || !Files.isRegularFile(file) || Files.size(file) <= 0
                    || Files.size(file) > MAX_FILE_BYTES
                    || !file.getFileName().toString().toLowerCase(java.util.Locale.ROOT).endsWith(".png")) {
                return false;
            }
            BufferedImage image = ImageIO.read(file.toFile());
            return image != null && image.getWidth() > 0 && image.getHeight() > 0
                    && image.getWidth() <= MAX_DIMENSION && image.getHeight() <= MAX_DIMENSION;
        } catch (IOException | RuntimeException e) {
            return false;
        }
    }
}
