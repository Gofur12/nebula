package dev.nebula.client.visual.sky;

import com.mojang.blaze3d.platform.NativeImage;
import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Stream;

/**
 * Client-local PNG sky picker with numbered-frame animation support.
 *
 * <p>Any PNG file name works. {@code frame_0.png ... frame_N.png} (up to 32) form an animation and
 * take priority over a single image. Textures are created and replaced only from the client tick
 * or the menu, never from inside a render pass, and every replaced texture is closed.</p>
 */
public final class CustomSkyAssets {
    private static final Path DIRECTORY =
            FabricLoader.getInstance().getConfigDir().resolve("nebulaclient/sky");
    private static final String DEFAULT_NAME = "default_nebula.png";
    private static final int MAX_FRAMES = 32;
    private static final int TICKS_PER_FRAME = 2;

    private static List<DynamicTexture> frames = List.of();
    private static DynamicTexture whiteTexture;
    private static Path selectedImage;
    private static FileTime lastModified;
    private static long ticksUntilCheck;
    private static int animationTicks;
    private static int currentFrame;
    private static boolean panorama;

    private CustomSkyAssets() {}

    public static void initialize() {
        try {
            Files.createDirectories(DIRECTORY);
            Path bundled = DIRECTORY.resolve(DEFAULT_NAME);
            if (!Files.exists(bundled)) {
                try (InputStream input = CustomSkyAssets.class.getResourceAsStream(
                        "/assets/nebulaclient/textures/sky/default_nebula.png")) {
                    if (input != null) Files.copy(input, bundled);
                }
            }
            selectedImage = pickDefault();
            lastModified = null;
            ticksUntilCheck = 0;
            NebulaClient.LOGGER.info("Custom Sky PNG folder: {}", DIRECTORY.toAbsolutePath());
        } catch (IOException exception) {
            NebulaClient.LOGGER.warn("Could not prepare Custom Sky assets", exception);
        }
    }

    /** The bundled image when present, otherwise the first PNG in the folder (any file name). */
    private static Path pickDefault() throws IOException {
        List<Path> choices = singleImages();
        for (Path path : choices) {
            if (path.getFileName().toString().equalsIgnoreCase(DEFAULT_NAME)) return path;
        }
        return choices.isEmpty() ? null : choices.get(0);
    }

    private static List<Path> singleImages() throws IOException {
        return findPngs().stream()
                .filter(path -> !path.getFileName().toString().toLowerCase(Locale.ROOT).matches("frame_[0-9]+\\.png"))
                .toList();
    }

    /** Loads the selected PNG; numbered frames take priority. Safe to call repeatedly. */
    public static boolean reload() {
        Minecraft client = Minecraft.getInstance();
        if (client == null) return false;
        List<DynamicTexture> replacement = new ArrayList<>();
        try {
            Files.createDirectories(DIRECTORY);
            if (selectedImage == null || !Files.isRegularFile(selectedImage)) selectedImage = pickDefault();

            List<Path> animation = new ArrayList<>();
            for (int i = 0; i < MAX_FRAMES; i++) {
                Path frame = DIRECTORY.resolve("frame_" + i + ".png");
                if (!Files.isRegularFile(frame)) break;
                animation.add(frame);
            }
            List<Path> source = !animation.isEmpty() ? animation
                    : selectedImage != null ? List.of(selectedImage) : List.of();
            if (source.isEmpty()) {
                lastModified = latestTimestamp();
                release();
                return false;
            }

            boolean wide = false;
            for (int i = 0; i < source.size(); i++) {
                Path path = source.get(i);
                try (InputStream input = Files.newInputStream(path)) {
                    NativeImage image = NativeImage.read(input);
                    if (i == 0) wide = image.getWidth() >= image.getHeight() * 1.9F;
                    try {
                        replacement.add(new DynamicTexture(() -> "Nebula Sky: " + path.getFileName(), image));
                    } catch (RuntimeException exception) {
                        image.close();
                        throw exception;
                    }
                }
            }
            List<DynamicTexture> previous = frames;
            frames = List.copyOf(replacement);
            panorama = wide;
            currentFrame = animationTicks = 0;
            lastModified = latestTimestamp();
            previous.forEach(DynamicTexture::close);
            NebulaClient.LOGGER.info("Loaded Custom Sky image(s): {} (panorama mapping: {})", source, wide);
            return true;
        } catch (IOException | RuntimeException exception) {
            replacement.forEach(DynamicTexture::close);
            NebulaClient.LOGGER.error("Could not load Custom Sky PNG from {}", DIRECTORY, exception);
            return false;
        }
    }

    public static boolean selectRandom() {
        try {
            List<Path> choices = singleImages();
            if (choices.isEmpty()) return false;
            selectedImage = choices.get(ThreadLocalRandom.current().nextInt(choices.size()));
            return reload();
        } catch (IOException exception) {
            NebulaClient.LOGGER.warn("Could not list Custom Sky PNG files", exception);
            return false;
        }
    }

    private static List<Path> findPngs() throws IOException {
        if (!Files.isDirectory(DIRECTORY)) return List.of();
        try (Stream<Path> files = Files.list(DIRECTORY)) {
            return files.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".png"))
                    .sorted(Comparator.comparing(path -> path.getFileName().toString().toLowerCase(Locale.ROOT)))
                    .toList();
        }
    }

    private static FileTime latestTimestamp() throws IOException {
        FileTime latest = FileTime.fromMillis(0);
        for (Path path : findPngs()) {
            FileTime timestamp = Files.getLastModifiedTime(path);
            if (timestamp.compareTo(latest) > 0) latest = timestamp;
        }
        return latest;
    }

    /** True when the image texture is what the active style needs. */
    private static boolean imageWanted() {
        NebulaConfig config = NebulaConfig.get();
        return config.customSkyEnabled && !config.cyberspaceEnabled && "IMAGE".equals(config.customSkyStyle);
    }

    /** Client tick: advances the animation and hot-reloads changed PNG files. */
    public static void tick() {
        if (!imageWanted()) {
            // Free the GPU copies while the image is not in use; they reload on demand.
            if (!frames.isEmpty()) release();
            lastModified = null;
            ticksUntilCheck = 0;
            return;
        }
        if (frames.size() > 1 && ++animationTicks >= TICKS_PER_FRAME) {
            animationTicks = 0;
            currentFrame = (currentFrame + 1) % frames.size();
        }
        if (--ticksUntilCheck > 0 && !frames.isEmpty()) return;
        ticksUntilCheck = 40;
        try {
            FileTime current = latestTimestamp();
            if (frames.isEmpty() || lastModified == null || !lastModified.equals(current)) reload();
        } catch (IOException exception) {
            NebulaClient.LOGGER.warn("Could not check Custom Sky PNG timestamps", exception);
        }
    }

    public static DynamicTexture texture() {
        return frames.isEmpty() ? null : frames.get(Math.min(currentFrame, frames.size() - 1));
    }

    /** A 1x1 white texture so gradient-only styles can reuse the textured sky pipeline. */
    public static DynamicTexture whiteTexture() {
        if (whiteTexture != null) return whiteTexture;
        NativeImage image = null;
        try {
            image = new NativeImage(1, 1, false);
            image.setPixel(0, 0, 0xFFFFFFFF);
            whiteTexture = new DynamicTexture(() -> "Nebula Sky gradient base", image);
        } catch (RuntimeException exception) {
            if (image != null) image.close();
            whiteTexture = null;
            NebulaClient.LOGGER.warn("Could not create the gradient base texture", exception);
        }
        return whiteTexture;
    }

    public static boolean isLoaded() { return !frames.isEmpty(); }
    public static int frameCount() { return frames.size(); }
    /** True for 2:1 (or wider) images, which are mapped as full equirectangular panoramas. */
    public static boolean isPanorama() { return panorama; }
    public static String selectedName() {
        return selectedImage == null ? "No PNG selected" : selectedImage.getFileName().toString();
    }
    public static Path imagePath() { return DIRECTORY; }

    private static void release() {
        List<DynamicTexture> old = frames;
        frames = List.of();
        currentFrame = animationTicks = 0;
        old.forEach(DynamicTexture::close);
    }

    public static void close() {
        release();
        if (whiteTexture != null) {
            whiteTexture.close();
            whiteTexture = null;
        }
        ticksUntilCheck = 0;
        lastModified = null;
    }
}
