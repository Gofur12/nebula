package dev.nebula.client.visual.cosmetic;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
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
            List<CosmeticGeometryCompiler.Geometry> geometry,
            CosmeticMesh mesh,
            CosmeticTransform defaultTransform
    ) {}

    private static volatile List<CosmeticAsset> assets = List.of();
    private static volatile Map<String, CosmeticAsset> assetsById = Map.of();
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

    /** O(1) lookup used by the render layer; avoids scanning the catalog every frame. */
    public static CosmeticAsset find(String id) {
        return id == null ? null : assetsById.get(id);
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
        Map<String, CosmeticAsset> index = new HashMap<>();
        for (CosmeticAsset asset : loaded) index.putIfAbsent(asset.id(), asset);
        assetsById = Collections.unmodifiableMap(index);
        assets = Collections.unmodifiableList(loaded);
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
            int[] dimensions = pngDimensions(png);
            long pixels = (long) dimensions[0] * dimensions[1];
            if (dimensions[0] <= 0 || dimensions[1] <= 0 || pixels > MAX_TEXTURE_PIXELS) {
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
            CosmeticMesh mesh = CosmeticMesh.bake(compiledGeometry);
            if (mesh.isEmpty()) throw new IOException("geometry baked to zero faces");
            loaded.add(new CosmeticAsset(id, name, author, category, path, root.deepCopy(),
                    png, dimensions[0], dimensions[1], compiledGeometry, mesh,
                    CosmeticTransform.fromDefinition(root)));
        } catch (Exception exception) {
            rejected.add(directory().relativize(path) + ": " + exception.getMessage());
        }
    }

    private static final byte[] PNG_SIGNATURE =
            {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};

    /**
     * Reads the PNG IHDR width/height without java.awt or javax.imageio (neither is
     * reliably present on Android runtimes). Full decoding happens later through
     * Minecraft's own NativeImage when the texture is uploaded.
     */
    static int[] pngDimensions(byte[] png) throws IOException {
        if (png.length < 24) throw new IOException("embedded texture is too small to be a PNG");
        for (int i = 0; i < PNG_SIGNATURE.length; i++) {
            if (png[i] != PNG_SIGNATURE[i]) throw new IOException("embedded texture is not a PNG");
        }
        if (png[12] != 'I' || png[13] != 'H' || png[14] != 'D' || png[15] != 'R') {
            throw new IOException("PNG is missing its IHDR header");
        }
        int width = ((png[16] & 0xFF) << 24) | ((png[17] & 0xFF) << 16) | ((png[18] & 0xFF) << 8) | (png[19] & 0xFF);
        int height = ((png[20] & 0xFF) << 24) | ((png[21] & 0xFF) << 16) | ((png[22] & 0xFF) << 8) | (png[23] & 0xFF);
        return new int[]{width, height};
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
                    JsonArray size = cube.getAsJsonArray("size");
                    if (size.get(0).getAsDouble() <= 0 || size.get(1).getAsDouble() <= 0
                            || size.get(2).getAsDouble() <= 0) {
                        throw new IOException("cube size must be positive");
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
