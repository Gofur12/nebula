package dev.nebula.client.visual.sky;

import dev.nebula.client.NebulaClient;
import net.fabricmc.loader.api.FabricLoader;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;

/** Filesystem boundary and built-in artwork library for Custom Sky PNG layers. */
public final class CustomSkyAssets {
    public static final long MAX_FILE_BYTES = 32L * 1024L * 1024L;
    public static final int MAX_DIMENSION = 8192;
    public static final long MAX_PIXELS = 16L * 1024L * 1024L;
    private static final int WIDTH = 1024, HEIGHT = 512;
    private static final List<String> PRESETS = List.of(
            "cosmic_sunset.png", "milky_way.png", "blue_nebula.png",
            "anime_cumulus.png", "anime_sunset.png", "anime_night.png",
            "anime_galaxy.png", "aurora.png", "black_hole.png", "andromeda.png"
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

    public static void initialize() {
        try {
            Files.createDirectories(directory());
            for (String preset : PRESETS) {
                Path file = directory().resolve(preset);
                // Never overwrite user artwork or edits to a bundled preset.
                if (!Files.exists(file)) writeBuiltin(file, preset);
            }
            Path selected = selectedTexture();
            if (Files.exists(selected) && !isValidPng(selected)) {
                NebulaClient.LOGGER.warn("Custom Sky image is invalid: {}", selected);
            }
        } catch (IOException e) {
            NebulaClient.LOGGER.warn("Could not prepare Custom Sky asset directory", e);
        }
    }

    private static void writeBuiltin(Path file, String preset) throws IOException {
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        try {
            Color top = new Color(8, 5, 35), bottom = new Color(66, 24, 100);
            switch (preset) {
                case "cosmic_sunset.png", "anime_sunset.png" -> { top = new Color(35, 20, 82); bottom = new Color(244, 112, 126); }
                case "blue_nebula.png" -> { top = new Color(3, 17, 55); bottom = new Color(22, 110, 180); }
                case "anime_cumulus.png" -> { top = new Color(76, 125, 196); bottom = new Color(241, 174, 191); }
                case "anime_night.png" -> { top = new Color(5, 8, 38); bottom = new Color(34, 42, 104); }
                case "aurora.png" -> { top = new Color(2, 9, 32); bottom = new Color(10, 76, 91); }
                case "black_hole.png" -> { top = new Color(4, 2, 19); bottom = new Color(47, 8, 77); }
                case "andromeda.png", "milky_way.png", "anime_galaxy.png" -> { top = new Color(4, 5, 30); bottom = new Color(48, 28, 94); }
            }
            g.setPaint(new GradientPaint(0, 0, top, 0, HEIGHT, bottom));
            g.fillRect(0, 0, WIDTH, HEIGHT);
            Random random = new Random(preset.hashCode());
            if (preset.contains("cumulus") || preset.contains("sunset")) {
                for (int i = 0; i < 42; i++) {
                    int x = random.nextInt(WIDTH), y = 190 + random.nextInt(280);
                    int w = 45 + random.nextInt(120), h = 18 + random.nextInt(45);
                    g.setColor(new Color(255, 220, 239, 24 + random.nextInt(45)));
                    g.fillOval(x, y, w, h);
                    g.setColor(new Color(255, 244, 250, 20));
                    g.fillOval(x + w / 5, y - h / 3, w / 2, h);
                }
            } else {
                for (int i = 0; i < 1500; i++) {
                    int x = random.nextInt(WIDTH), y = random.nextInt(HEIGHT);
                    int a = 55 + random.nextInt(180), r = random.nextInt(3) == 0 ? 190 : 225;
                    g.setColor(new Color(r, 210 + random.nextInt(46), 255, a));
                    int s = random.nextInt(3) == 0 ? 2 : 1;
                    g.fillOval(x, y, s, s);
                }
                if (preset.equals("black_hole.png")) {
                    g.setColor(new Color(150, 45, 255, 85));
                    g.setStroke(new BasicStroke(26));
                    g.drawOval(355, 125, 310, 250);
                    g.setColor(new Color(4, 2, 12, 255));
                    g.fillOval(420, 155, 185, 200);
                } else if (preset.equals("andromeda.png") || preset.equals("milky_way.png") || preset.equals("anime_galaxy.png")) {
                    g.setColor(new Color(180, 150, 255, 42));
                    g.setStroke(new BasicStroke(34));
                    g.drawOval(180, 180, 650, 145);
                    g.setColor(new Color(245, 226, 255, 180));
                    g.fillOval(495, 228, 28, 28);
                } else if (preset.equals("aurora.png")) {
                    for (int i = 0; i < 7; i++) {
                        g.setColor(new Color(60, 255, 190, 24));
                        g.setStroke(new BasicStroke(18 + i * 2));
                        g.drawArc(100 + i * 90, 40, 520, 430, 5, 155);
                    }
                }
            }
        } finally { g.dispose(); }
        ImageIO.write(image, "png", file.toFile());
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
