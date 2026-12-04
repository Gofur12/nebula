package dev.nebula.client.visual.cosmetic;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Discovers and validates Bedrock-geometry cosmetic definitions supplied by the user.
 *
 * <p>Definitions are read from {@code config/nebula/cosmetics}. The original JSON is
 * retained in each entry so a renderer can consume the geometry without lossy conversion.
 * Texture bytes are decoded and dimension-checked once during reload, not per frame.</p>
 */
public final class CosmeticAssetManager {
    private static final long MAX_FILE_BYTES = 8L * 1024L * 1024L;
    private static final long MAX_TEXTURE_PIXELS = 16L * 1024L * 1024L;
    private static final AtomicLong GENERATION = new AtomicLong();

    public record CosmeticAsset(
            String id,
            String name,
            String author,
            int category,
            Path source,
            JsonObject definition,
            byte[] texturePng,
            int textureWidth,
            int textureHeight,
            List<CosmeticGeometryCompiler.Geometry> geometry
    ) {}

    private static volatile List<CosmeticAsset> assets = List.of();
    /** Immutable id -> asset index, swapped atomically whenever {@link #assets} is. */
    private static volatile java.util.Map<String, CosmeticAsset> byId = java.util.Map.of();
    private static volatile List<String> errors = List.of();
    private static long ticksUntilScan;
    private static long fileSnapshot = Long.MIN_VALUE;

    private CosmeticAssetManager() {}

    public static Path directory() {
        return FabricLoader.getInstance().getConfigDir().resolve("nebula").resolve("cosmetics");
    }

    public static long generation() {
        return GENERATION.get();
    }

    public static List<CosmeticAsset> assets() {
        return assets;
    }

    /**
     * O(1) id lookup for the render path. The render layer runs once per player per
     * frame, so a linear scan of every installed cosmetic there showed up as steady
     * allocation on mobile GPUs; this index is rebuilt only when the assets reload.
     */
    public static CosmeticAsset asset(String id) {
        return id == null ? null : byId.get(id);
    }

    public static List<String> errors() {
        return errors;
    }

    public static synchronized int reload() {
        Path root = directory();
        List<CosmeticAsset> loaded = new ArrayList<>();
        List<String> rejected = new ArrayList<>();
        try {
            Files.createDirectories(root);
            importBundledAssets(root, rejected);
            try (var paths = Files.walk(root)) {
                paths.filter(Files::isRegularFile)
                        .filter(path -> path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".json"))
                        .sorted(Comparator.comparing(path -> root.relativize(path).toString().toLowerCase(Locale.ROOT)))
                        .forEach(path -> loadOne(path, loaded, rejected));
            }
        } catch (IOException exception) {
            rejected.add("Could not scan " + root + ": " + exception.getMessage());
        }
        java.util.Map<String, CosmeticAsset> index = new java.util.HashMap<>(loaded.size() * 2);
        for (CosmeticAsset asset : loaded) index.put(asset.id(), asset);
        assets = Collections.unmodifiableList(loaded);
        byId = java.util.Map.copyOf(index);
        errors = Collections.unmodifiableList(rejected);
        GENERATION.incrementAndGet();
        fileSnapshot = snapshot(root);
        return loaded.size();
    }

    /**
     * Seeds the editable config directory from the cosmetic pack bundled with Nebula.
     * Existing files always win, so updates never overwrite user customizations.
     */
    private static void importBundledAssets(Path root, List<String> rejected) {
        try (var index = CosmeticAssetManager.class.getResourceAsStream(
                "/assets/nebulaclient/cosmetics/index.txt")) {
            if (index == null) return;
            try (var reader = new java.io.BufferedReader(
                    new java.io.InputStreamReader(index, java.nio.charset.StandardCharsets.UTF_8))) {
                String relative;
                while ((relative = reader.readLine()) != null) {
                    if (relative.isBlank()) continue;
                    Path normalized = Path.of(relative).normalize();
                    if (normalized.isAbsolute() || normalized.startsWith("..")) {
                        rejected.add("Ignored unsafe bundled cosmetic path: " + relative);
                        continue;
                    }
                    Path target = root.resolve(normalized).normalize();
                    if (!target.startsWith(root) || Files.exists(target)) continue;
                    String resource = "/" + relative.replace('\\', '/');
                    try (var input = CosmeticAssetManager.class.getResourceAsStream(resource)) {
                        if (input == null) {
                            rejected.add(relative + ": bundled resource missing");
                            continue;
                        }
                        Files.createDirectories(target.getParent());
                        Files.copy(input, target);
                    }
                }
            }
        } catch (IOException exception) {
            rejected.add("Could not import bundled cosmetic pack: " + exception.getMessage());
        }
    }

    /** Polls for edits to user JSON files and reloads the immutable asset list. */
    public static void tick() {
        if (--ticksUntilScan > 0) return;
        ticksUntilScan = 40;
        long current = snapshot(directory());
        if (current != Long.MIN_VALUE && current != fileSnapshot) reload();
    }

    private static long snapshot(Path root) {
        if (!Files.isDirectory(root)) return Long.MIN_VALUE;
        long hash = 0xcbf29ce484222325L;
        try (var paths = Files.walk(root)) {
            for (Path path : paths.filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".json"))
                    .sorted().toList()) {
                hash ^= path.toAbsolutePath().toString().hashCode();
                hash *= 0x100000001b3L;
                hash ^= Files.size(path);
                hash *= 0x100000001b3L;
                hash ^= Files.getLastModifiedTime(path).toMillis();
                hash *= 0x100000001b3L;
            }
            return hash;
        } catch (IOException exception) {
            return Long.MIN_VALUE;
        }
    }

    private static void loadOne(Path path, List<CosmeticAsset> loaded, List<String> rejected) {
        try {
            long size = Files.size(path);
            if (size <= 0 || size > MAX_FILE_BYTES) {
                throw new IOException("file size outside supported range (1..8 MiB)");
            }
            JsonElement parsed = JsonParser.parseString(Files.readString(path));
            if (!parsed.isJsonObject()) throw new IOException("root must be a JSON object");
            JsonObject root = parsed.getAsJsonObject();
            String name = string(root, "name", stripExtension(path.getFileName().toString()));
            String author = string(root, "author", "Unknown");
            int category = integer(root, "category", 0);

            String encoded = string(root, "texture", "");
            if (encoded.isBlank()) throw new IOException("missing embedded PNG texture");
            byte[] png;
            try {
                png = Base64.getDecoder().decode(encoded);
            } catch (IllegalArgumentException exception) {
                throw new IOException("texture is not valid Base64", exception);
            }
            var image = ImageIO.read(new ByteArrayInputStream(png));
            if (image == null) throw new IOException("embedded texture is not a supported image");
            long pixels = (long) image.getWidth() * image.getHeight();
            if (image.getWidth() <= 0 || image.getHeight() <= 0 || pixels > MAX_TEXTURE_PIXELS) {
                throw new IOException("texture dimensions exceed supported limits");
            }

            JsonObject model = root.getAsJsonObject("model");
            if (model == null || !model.has("minecraft:geometry")
                    || !model.get("minecraft:geometry").isJsonArray()) {
                throw new IOException("missing Bedrock minecraft:geometry array");
            }
            JsonArray geometry = model.getAsJsonArray("minecraft:geometry");
            if (geometry.isEmpty()) throw new IOException("geometry array is empty");
            validateGeometry(geometry);

            String relative = directory().relativize(path).toString().replace('\\', '/');
            String id = relative.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9/._-]+", "_");
            List<CosmeticGeometryCompiler.Geometry> compiledGeometry =
                    CosmeticGeometryCompiler.compile(root);
            if (compiledGeometry.isEmpty()) {
                throw new IOException("geometry compiler produced no renderable geometry");
            }
            loaded.add(new CosmeticAsset(id, name, author, category, path, root.deepCopy(),
                    png, image.getWidth(), image.getHeight(), compiledGeometry));
        } catch (Exception exception) {
            rejected.add(directory().relativize(path) + ": " + exception.getMessage());
        }
    }

    /**
     * Bounds model complexity and rejects malformed coordinates before a renderer
     * consumes the definition. This also prevents pathological packs from creating
     * unbounded vertex work or non-finite transforms.
     */
    private static void validateGeometry(JsonArray geometries) throws IOException {
        int totalBones = 0;
        int totalCubes = 0;
        for (JsonElement geometryElement : geometries) {
            if (!geometryElement.isJsonObject()) throw new IOException("geometry entry must be an object");
            JsonObject geometry = geometryElement.getAsJsonObject();
            JsonArray bones = geometry.getAsJsonArray("bones");
            if (bones == null) throw new IOException("geometry is missing bones");
            totalBones += bones.size();
            if (totalBones > 256) throw new IOException("model exceeds 256 bones");
            for (JsonElement boneElement : bones) {
                if (!boneElement.isJsonObject()) throw new IOException("bone entry must be an object");
                JsonObject bone = boneElement.getAsJsonObject();
                validateVector(bone, "pivot", false, 512.0);
                validateVector(bone, "rotation", false, 3600.0);
                JsonArray cubes = bone.getAsJsonArray("cubes");
                if (cubes == null) continue;
                totalCubes += cubes.size();
                if (totalCubes > 4096) throw new IOException("model exceeds 4096 cubes");
                for (JsonElement cubeElement : cubes) {
                    if (!cubeElement.isJsonObject()) throw new IOException("cube entry must be an object");
                    JsonObject cube = cubeElement.getAsJsonObject();
                    validateVector(cube, "origin", true, 512.0);
                    validateVector(cube, "size", true, 128.0);
                    validateVector(cube, "rotation", false, 3600.0);
                    validateVector(cube, "pivot", false, 512.0);
                    validateCubeUv(cube);
                    // Bedrock cosmetics are very often flat planes (a tattoo, an eye,
                    // a sign): at least one dimension is 0. Those are valid and render
                    // as a single textured face, so only reject a cube with no area at
                    // all or a negative dimension.
                    JsonArray size = cube.getAsJsonArray("size");
                    double sx = size.get(0).getAsDouble();
                    double sy = size.get(1).getAsDouble();
                    double sz = size.get(2).getAsDouble();
                    // Negative size is a Bedrock mirror and is normalised by the
                    // compiler, so only a cube with no area at all is invalid.
                    if ((sx == 0 && sy == 0) || (sx == 0 && sz == 0) || (sy == 0 && sz == 0)) {
                        throw new IOException("cube size must have at least two non-zero axes");
                    }
                }
            }
        }
        if (totalBones == 0) throw new IOException("model contains no bones");
    }

    private static void validateCubeUv(JsonObject cube) throws IOException {
        if (!cube.has("uv")) throw new IOException("cube is missing uv");
        JsonElement uv = cube.get("uv");
        if (uv.isJsonArray()) {
            validateVector(cube, "uv", true, 4096.0);
            return;
        }
        if (!uv.isJsonObject()) throw new IOException("uv must be a two-number array or per-face object");
        JsonObject faces = uv.getAsJsonObject();
        boolean found = false;
        for (String face : List.of("north", "south", "east", "west", "up", "down")) {
            if (!faces.has(face)) continue;
            found = true;
            if (!faces.get(face).isJsonObject()) throw new IOException("uv face " + face + " must be an object");
            JsonObject faceUv = faces.getAsJsonObject(face);
            validateUvPair(faceUv, "uv", face);
            validateUvPair(faceUv, "uv_size", face);
        }
        if (!found) throw new IOException("uv object contains no supported faces");
    }

    private static void validateUvPair(JsonObject object, String key, String face) throws IOException {
        JsonElement element = object.get(key);
        if (element == null || !element.isJsonArray() || element.getAsJsonArray().size() != 2) {
            throw new IOException("uv face " + face + " is missing a two-number " + key);
        }
        for (JsonElement component : element.getAsJsonArray()) {
            if (!component.isJsonPrimitive() || !component.getAsJsonPrimitive().isNumber()
                    || !Double.isFinite(component.getAsDouble()) || Math.abs(component.getAsDouble()) > 4096.0) {
                throw new IOException("uv face " + face + " has an invalid " + key);
            }
        }
    }

    private static void validateVector(JsonObject object, String key, boolean required, double maxAbs)
            throws IOException {
        if (!object.has(key)) {
            if (required) throw new IOException("cube is missing " + key);
            return;
        }
        JsonElement element = object.get(key);
        int expectedComponents = "uv".equals(key) ? 2 : 3;
        if (!element.isJsonArray() || element.getAsJsonArray().size() != expectedComponents) {
            throw new IOException(key + " must contain exactly " + expectedComponents + " numbers");
        }
        for (JsonElement component : element.getAsJsonArray()) {
            if (!component.isJsonPrimitive() || !component.getAsJsonPrimitive().isNumber()) {
                throw new IOException(key + " must contain only numbers");
            }
            double value = component.getAsDouble();
            if (!Double.isFinite(value) || Math.abs(value) > maxAbs) {
                throw new IOException(key + " contains an out-of-range value");
            }
        }
    }

    private static String string(JsonObject object, String key, String fallback) {
        return object.has(key) && object.get(key).isJsonPrimitive()
                ? object.get(key).getAsString() : fallback;
    }

    private static int integer(JsonObject object, String key, int fallback) {
        try {
            return object.has(key) ? object.get(key).getAsInt() : fallback;
        } catch (RuntimeException ignored) {
            return fallback;
        }
    }

    private static String stripExtension(String file) {
        int dot = file.lastIndexOf('.');
        return dot > 0 ? file.substring(0, dot) : file;
    }
}
