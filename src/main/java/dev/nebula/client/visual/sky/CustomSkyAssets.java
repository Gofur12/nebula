package dev.nebula.client.visual.sky;

import dev.nebula.client.NebulaClient;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Stream;

/** Client-local PNG sky picker with numbered-frame animation support. */
public final class CustomSkyAssets {
    private static final Identifier TEXTURE_ID =
            Identifier.fromNamespaceAndPath(NebulaClient.MOD_ID, "custom_sky");
    private static final Path DIRECTORY =
            FabricLoader.getInstance().getConfigDir().resolve("nebulaclient/sky");
    private static final int MAX_FRAMES = 32;
    private static final int TICKS_PER_FRAME = 2;

    private static List<DynamicTexture> frames = List.of();
    private static Path selectedImage;
    private static FileTime lastModified;
    private static long ticksUntilCheck;
    private static int animationTicks;
    private static int currentFrame;

    private CustomSkyAssets() {}

    public static void initialize() {
        try {
            Files.createDirectories(DIRECTORY);
            Path bundled = DIRECTORY.resolve("default_nebula.png");
            if (!Files.exists(bundled)) {
                try (InputStream input = CustomSkyAssets.class.getResourceAsStream(
                        "/assets/nebulaclient/textures/sky/default_nebula.png")) {
                    if (input != null) Files.copy(input, bundled);
                }
            }
            selectedImage = findPngs().stream()
                    .filter(path -> path.getFileName().toString().equalsIgnoreCase("default_nebula.png"))
                    .findFirst().orElse(null);
            lastModified = null;
            ticksUntilCheck = 0;
            NebulaClient.LOGGER.info("Custom Sky PNG folder: {}", DIRECTORY.toAbsolutePath());
        } catch (IOException exception) {
            NebulaClient.LOGGER.warn("Could not prepare Custom Sky assets", exception);
        }
    }

    /** Loads the selected PNG; numbered frame_0.png..frame_N.png take priority for animation. */
    public static boolean reload() {
        Minecraft client = Minecraft.getInstance();
        if (client == null) return false;
        List<DynamicTexture> replacement = new ArrayList<>();
        try {
            Files.createDirectories(DIRECTORY);
            List<Path> animation = new ArrayList<>();
            for (int i = 0; i < MAX_FRAMES; i++) {
                Path frame = DIRECTORY.resolve("frame_" + i + ".png");
                if (!Files.isRegularFile(frame)) break;
                animation.add(frame);
            }
            List<Path> source = animation.isEmpty()
                    ? (selectedImage != null && Files.isRegularFile(selectedImage)
                        ? List.of(selectedImage) : List.of())
                    : animation;
            if (source.isEmpty()) {
                lastModified = latestTimestamp();
                return false;
            }
            for (int i = 0; i < source.size(); i++) {
                Path path = source.get(i);
                try (InputStream input = Files.newInputStream(path)) {
                    replacement.add(new DynamicTexture(() -> "Nebula Sky: " + path.getFileName(),
                            com.mojang.blaze3d.platform.NativeImage.read(input)));
                }
            }
            // Registering under a stable id replaces the old entry, but the old
            // DynamicTexture must still be released or its GPU texture leaks on every
            // reload. Register first so the renderer never sees an unregistered texture.
            List<DynamicTexture> previous = frames;
            List<DynamicTexture> registered = new ArrayList<>();
            for (int i = 0; i < replacement.size(); i++) {
                Identifier id = frameId(i);
                client.getTextureManager().register(id, replacement.get(i));
                registered.add(replacement.get(i));
            }
            frames = List.copyOf(registered);
            currentFrame = animationTicks = 0;
            lastModified = latestTimestamp();
            for (DynamicTexture old : previous) {
                old.close();
            }
            NebulaClient.LOGGER.info("Loaded Custom Sky image(s): {}", source);
            return true;
        } catch (IOException | RuntimeException exception) {
            replacement.forEach(DynamicTexture::close);
            NebulaClient.LOGGER.error("Could not load Custom Sky PNG from {}", DIRECTORY, exception);
            return false;
        }
    }

    public static boolean selectRandom() {
        try {
            List<Path> choices = findPngs().stream()
                    .filter(path -> !path.getFileName().toString().matches("frame_[0-9]+\\.png"))
                    .toList();
            if (choices.isEmpty()) return false;
            selectedImage = choices.get(ThreadLocalRandom.current().nextInt(choices.size()));
            return reload();
        } catch (IOException exception) {
            NebulaClient.LOGGER.warn("Could not list Custom Sky PNG files", exception);
            return false;
        }
    }

    private static List<Path> findPngs() throws IOException {
        try (Stream<Path> files = Files.list(DIRECTORY)) {
            return files.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().toLowerCase(java.util.Locale.ROOT).endsWith(".png"))
                    .sorted(Comparator.comparing(path -> path.getFileName().toString().toLowerCase(java.util.Locale.ROOT)))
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

    public static void tick() {
        if (!frames.isEmpty() && frames.size() > 1 && ++animationTicks >= TICKS_PER_FRAME) {
            animationTicks = 0;
            currentFrame = (currentFrame + 1) % frames.size();
         }
        if (--ticksUntilCheck > 0) return;
        ticksUntilCheck = 40;
        try {
            FileTime current = latestTimestamp();
            if (lastModified == null || !lastModified.equals(current)) reload();
        } catch (IOException exception) {
            NebulaClient.LOGGER.warn("Could not check Custom Sky PNG timestamps", exception);
        }
    }

    /** Per-frame texture id, so animation can bind different frames without re-registering. */
    private static Identifier frameId(int frame) {
        return frame == 0 ? TEXTURE_ID
                : Identifier.fromNamespaceAndPath(NebulaClient.MOD_ID, "custom_sky_" + frame);
    }

    public static Identifier textureId() {
        return frames.isEmpty() ? null
                : frameId(Math.max(0, Math.min(currentFrame, frames.size() - 1)));
    }

    public static DynamicTexture texture() {
        return frames.isEmpty() ? null : frames.get(Math.min(currentFrame, frames.size() - 1));
    }

    public static boolean isLoaded() { return !frames.isEmpty(); }
    public static int frameCount() { return frames.size(); }
    public static String selectedName() {
        return selectedImage == null ? "No PNG selected" : selectedImage.getFileName().toString();
    }
    public static Path imagePath() { return DIRECTORY; }

    public static void close() {
        Minecraft client = Minecraft.getInstance();
        for (int i = 0; i < frames.size(); i++) {
            client.getTextureManager().release(frameId(i));
        }
        frames = List.of();
        currentFrame = animationTicks = 0;
        ticksUntilCheck = 0;
        lastModified = null;
    }
}
