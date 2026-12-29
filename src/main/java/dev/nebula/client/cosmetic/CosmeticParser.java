package dev.nebula.client.cosmetic;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Validates and parses one cosmetic JSON file. The file wraps a {@code minecraft:geometry} 1.12.0
 * model ({@code model}) and its texture as base64 PNG ({@code texture}). Pure Java, no Minecraft.
 */
public final class CosmeticParser {
    public static final int MAX_JSON_BYTES = 2 * 1024 * 1024;
    public static final int MAX_PNG_BYTES = 4 * 1024 * 1024;

    private CosmeticParser() {}

    public static CosmeticModel parse(byte[] json, CosmeticCategory category, String fileBase, String source)
            throws IOException {
        if (json == null || json.length == 0) throw new IOException("File is empty");
        if (json.length > MAX_JSON_BYTES) throw new IOException("File is larger than " + MAX_JSON_BYTES / 1024 + " KB");
        JsonElement rootEl;
        try {
            rootEl = JsonParser.parseString(new String(json, StandardCharsets.UTF_8));
        } catch (RuntimeException e) {
            throw new IOException("Invalid JSON: " + e.getMessage(), e);
        }
        if (rootEl == null || !rootEl.isJsonObject()) throw new IOException("Root is not a JSON object");
        JsonObject root = rootEl.getAsJsonObject();

        JsonObject model;
        if (root.has("model") && root.get("model").isJsonObject()) model = root.getAsJsonObject("model");
        else if (root.has("minecraft:geometry") || root.has("quads")) model = root;
        else if (root.has("elemen") || root.has("segmen_berantai")) model = null;
        else throw new IOException("No model found");

        if (!root.has("texture") || !root.get("texture").isJsonPrimitive()) {
            throw new IOException("Missing base64 \"texture\"");
        }
        String b64 = root.get("texture").getAsString().trim();
        int comma = b64.indexOf("base64,");
        if (b64.startsWith("data:") && comma >= 0) b64 = b64.substring(comma + 7);
        byte[] png;
        try {
            png = Base64.getMimeDecoder().decode(b64);
        } catch (IllegalArgumentException e) {
            throw new IOException("Texture is not valid base64");
        }
        if (png.length > MAX_PNG_BYTES) throw new IOException("Texture is larger than " + MAX_PNG_BYTES / 1024 + " KB");
        int[] size = PngCodec.size(png);

        CosmeticGeometry geometry;
        try {
            geometry = model == null ? new CustomCosmeticAnimation(root).bake(0, 0, 0) : model.has("quads")
                    ? CosmeticGeometry.fromQuads(model, size[0], size[1])
                    : CosmeticGeometry.parse(model);
        } catch (IllegalArgumentException e) {
            throw new IOException("Geometry: " + e.getMessage(), e);
        }
        if (geometry.quadCount == 0) throw new IOException("Geometry produced no faces");

        String name = fileBase;
        if (root.has("name") && root.get("name").isJsonPrimitive()) {
            String n = root.get("name").getAsString().trim();
            if (!n.isEmpty()) name = n.length() > 48 ? n.substring(0, 48) : n;
        }
        float scale = 1f;
        if (root.has("scale") && root.get("scale").isJsonPrimitive() && root.get("scale").getAsJsonPrimitive().isNumber()) {
            float s = root.get("scale").getAsFloat();
            if (s >= CosmeticTransform.MIN_SCALE && s <= CosmeticTransform.MAX_SCALE) scale = s;
        }
        CosmeticModel result = new CosmeticModel(category.folder + "/" + fileBase, name, category, geometry,
                png, size[0], size[1], scale, source);
        if (model == null) {
            int tint = 0xFFFFFFFF;
            if (root.has("warna_default")) {
                try { tint = 0xFF000000 | Integer.parseInt(root.get("warna_default").getAsString().replace("#", ""), 16); }
                catch (RuntimeException ignored) {}
            }
            result.setCustom(new CustomCosmeticAnimation(root), root.has("menyala") && root.get("menyala").getAsBoolean(), tint);
        }
        return result;
    }
}
