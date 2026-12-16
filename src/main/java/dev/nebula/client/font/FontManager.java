package dev.nebula.client.font;

import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.Identifier;


import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

/**
 * Turns plain strings into Components that use one of the Nebula font definitions
 * ({@code assets/nebulaclient/font/<id>.json}). Each definition lists the bundled TTF first and
 * falls back to Minecraft's default font, so a missing TTF never breaks rendering.
 */
public final class FontManager {
    private static final EnumMap<NebulaFont, Map<String, Component>> CACHE = new EnumMap<>(NebulaFont.class);
    private static final EnumMap<NebulaFont, Boolean> BUNDLED = new EnumMap<>(NebulaFont.class);

    private FontManager() {}

    public static NebulaFont current() {
        return NebulaFont.byId(NebulaConfig.get().font);
    }

    public static Component styled(String text) {
        return styled(text, current());
    }

    public static Component styled(String text, NebulaFont font) {
        Map<String, Component> per = CACHE.computeIfAbsent(font, f -> new HashMap<>());
        Component c = per.get(text);
        if (c != null) return c;
        if (per.size() > 3000) per.clear();
        if (!isBundled(font)) {
            c = Component.literal(text);
            per.put(text, c);
            return c;
        }
        try {
            JsonObject json = new JsonObject();
            json.addProperty("text", text);
            json.addProperty("font", hasLyricsZymuFont(font) ? "lyricszymu:" + font.id : NebulaClient.MOD_ID + ":" + font.id);
            c = ComponentSerialization.CODEC.parse(JsonOps.INSTANCE, json).result().orElse(null);
        } catch (Exception e) {
            c = null;
        }
        if (c == null) c = Component.literal(text);
        per.put(text, c);
        return c;
    }

    /** True when the TTF for this family is present in the loaded resources. */
    public static boolean isBundled(NebulaFont font) {
        Boolean b = BUNDLED.get(font);
        if (b == null) {
            try {
                var resources = Minecraft.getInstance().getResourceManager();
                b = resources.getResource(Identifier.fromNamespaceAndPath(NebulaClient.MOD_ID, "font/" + font.id + ".ttf"))
                        .isPresent() || hasLyricsZymuFont(font);
            } catch (Exception e) {
                b = false;
            }
            BUNDLED.put(font, b);
        }
        return b;
    }

    private static boolean hasLyricsZymuFont(NebulaFont font) {
        try {
            var resources = Minecraft.getInstance().getResourceManager();
            return resources.getResource(Identifier.fromNamespaceAndPath("lyricszymu", "font/" + font.id + ".json")).isPresent()
                    && resources.getResource(Identifier.fromNamespaceAndPath("lyricszymu", "ttf/" + font.id + ".ttf")).isPresent();
        } catch (Exception e) {
            return false;
        }
    }

    /** Call after resource reloads. */
    public static void clearCaches() {
        CACHE.clear();
        BUNDLED.clear();
    }
}
