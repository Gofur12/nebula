package dev.nebula.client.visual.cosmetic;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Converts Bedrock 1.12 geometry JSON into immutable, renderer-friendly model data.
 * Coordinates and pivots stay in Bedrock model units; the renderer applies the
 * Minecraft model-unit conversion and attachment transform at draw time.
 */
public final class CosmeticGeometryCompiler {
    public record Vec3(float x, float y, float z) {
        static Vec3 read(JsonObject object, String key, Vec3 fallback) {
            JsonElement element = object.get(key);
            if (element == null || !element.isJsonArray() || element.getAsJsonArray().size() != 3) {
                return fallback;
            }
            JsonArray values = element.getAsJsonArray();
            return new Vec3(values.get(0).getAsFloat(), values.get(1).getAsFloat(),
                    values.get(2).getAsFloat());
        }
    }

    public record Uv(float u, float v) {}

    /** Per-face Bedrock UV rectangle with pixel-space dimensions. */
    public record FaceUv(float u, float v, float width, float height) {}

    public record Cube(Vec3 origin, Vec3 size, Vec3 pivot, Vec3 rotation,
                       Uv uv, Map<String, FaceUv> faceUvs, float inflate) {}

    public record Bone(String name, String parent, Vec3 pivot, Vec3 rotation, List<Cube> cubes) {}

    public record Geometry(String identifier, int textureWidth, int textureHeight, List<Bone> bones) {}

    private CosmeticGeometryCompiler() {}

    public static List<Geometry> compile(JsonObject definition) {
        JsonObject model = definition.getAsJsonObject("model");
        if (model == null || !model.has("minecraft:geometry")
                || !model.get("minecraft:geometry").isJsonArray()) {
            return List.of();
        }

        List<Geometry> compiled = new ArrayList<>();
        for (JsonElement element : model.getAsJsonArray("minecraft:geometry")) {
            if (!element.isJsonObject()) continue;
            JsonObject geometry = element.getAsJsonObject();
            JsonObject description = geometry.has("description")
                    && geometry.get("description").isJsonObject()
                    ? geometry.getAsJsonObject("description") : new JsonObject();
            int textureWidth = positiveInt(description, "texture_width", 64);
            int textureHeight = positiveInt(description, "texture_height", 64);
            String identifier = string(description, "identifier", "geometry.unknown");

            List<Bone> bones = new ArrayList<>();
            JsonArray boneArray = geometry.getAsJsonArray("bones");
            if (boneArray != null) {
                for (JsonElement boneElement : boneArray) {
                    if (!boneElement.isJsonObject()) continue;
                    JsonObject bone = boneElement.getAsJsonObject();
                    List<Cube> cubes = new ArrayList<>();
                    JsonArray cubeArray = bone.getAsJsonArray("cubes");
                    if (cubeArray != null) {
                        for (JsonElement cubeElement : cubeArray) {
                            if (!cubeElement.isJsonObject()) continue;
                            JsonObject cube = cubeElement.getAsJsonObject();
                            JsonElement uvElement = cube.get("uv");
                            Uv baseUv = null;
                            Map<String, FaceUv> faceUvs = new LinkedHashMap<>();
                            if (uvElement != null && uvElement.isJsonArray() && uvElement.getAsJsonArray().size() >= 2) {
                                JsonArray uvArray = uvElement.getAsJsonArray();
                                baseUv = new Uv(uvArray.get(0).getAsFloat(), uvArray.get(1).getAsFloat());
                            } else if (uvElement != null && uvElement.isJsonObject()) {
                                JsonObject faces = uvElement.getAsJsonObject();
                                for (String face : List.of("north", "south", "east", "west", "up", "down")) {
                                    JsonElement faceElement = faces.get(face);
                                    if (faceElement == null || !faceElement.isJsonObject()) continue;
                                    JsonObject faceObject = faceElement.getAsJsonObject();
                                    JsonArray faceUv = faceObject.getAsJsonArray("uv");
                                    JsonArray uvSize = faceObject.getAsJsonArray("uv_size");
                                    if (faceUv == null || faceUv.size() < 2 || uvSize == null || uvSize.size() < 2) continue;
                                    faceUvs.put(face, new FaceUv(faceUv.get(0).getAsFloat(), faceUv.get(1).getAsFloat(),
                                            uvSize.get(0).getAsFloat(), uvSize.get(1).getAsFloat()));
                                }
                            }
                            if (baseUv == null && faceUvs.isEmpty()) continue;
                            cubes.add(new Cube(
                                    normalizeNegativeSize(
                                            Vec3.read(cube, "origin", new Vec3(0, 0, 0)),
                                            Vec3.read(cube, "size", new Vec3(0, 0, 0))),
                                    normalizeSize(Vec3.read(cube, "size", new Vec3(0, 0, 0))),
                                    Vec3.read(cube, "pivot", Vec3.read(bone, "pivot", new Vec3(0, 0, 0))),
                                    Vec3.read(cube, "rotation", new Vec3(0, 0, 0)),
                                    baseUv, Map.copyOf(faceUvs), number(cube, "inflate", 0.0f)
                            ));
                        }
                    }
                    bones.add(new Bone(
                            string(bone, "name", "bone_" + bones.size()),
                            string(bone, "parent", ""),
                            Vec3.read(bone, "pivot", new Vec3(0, 0, 0)),
                            Vec3.read(bone, "rotation", new Vec3(0, 0, 0)),
                            List.copyOf(cubes)
                    ));
                }
            }
            compiled.add(new Geometry(identifier, textureWidth, textureHeight, List.copyOf(bones)));
        }
        return List.copyOf(compiled);
    }

    /**
     * Bedrock allows a negative size to mirror a cube across that axis. The renderer
     * works in positive extents, so a negative size is turned into a positive one and
     * the origin is shifted to the far edge. Rejecting these files instead (the
     * previous behaviour) silently dropped valid bundled cosmetics.
     */
    private static Vec3 normalizeSize(Vec3 size) {
        return new Vec3(Math.abs(size.x()), Math.abs(size.y()), Math.abs(size.z()));
    }

    private static Vec3 normalizeNegativeSize(Vec3 origin, Vec3 size) {
        return new Vec3(size.x() < 0 ? origin.x() - Math.abs(size.x()) : origin.x(),
                size.y() < 0 ? origin.y() - Math.abs(size.y()) : origin.y(),
                size.z() < 0 ? origin.z() - Math.abs(size.z()) : origin.z());
    }

    private static String string(JsonObject object, String key, String fallback) {
        JsonElement value = object.get(key);
        return value != null && value.isJsonPrimitive() ? value.getAsString() : fallback;
    }

    private static int positiveInt(JsonObject object, String key, int fallback) {
        int value = object.has(key) ? object.get(key).getAsInt() : fallback;
        return value > 0 ? value : fallback;
    }

    private static float number(JsonObject object, String key, float fallback) {
        JsonElement value = object.get(key);
        return value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber()
                ? value.getAsFloat() : fallback;
    }
}
