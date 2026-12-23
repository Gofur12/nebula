package dev.nebula.client.font;

import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;


import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Turns plain strings into Components that use one of the Nebula font definitions
 * ({@code assets/nebulaclient/font/<id>.json}). Each definition lists the bundled TTF first and
 * falls back to Minecraft's default font, so a missing TTF never breaks rendering.
 */
public final class FontManager {
    private static final int MAX_CACHED_COMPONENTS_PER_FONT = 2048;
    private static final EnumMap<NebulaFont, Map<String, Component>> CACHE = new EnumMap<>(NebulaFont.class);
    private static final EnumMap<NebulaFont, Boolean> BUNDLED = new EnumMap<>(NebulaFont.class);

    private FontManager() {}

    public static NebulaFont current() {
        NebulaFont selected = NebulaFont.byId(NebulaConfig.get().font);
        if (!isBundled(selected)) {
            selected = NebulaFont.ROBOTO;
            NebulaConfig.get().font = selected.id;
        }
        return selected;
    }

    public static Component styled(String text) {
        return styled(text, current());
    }

    public static Component styled(String text, NebulaFont font) {
        Map<String, Component> per = CACHE.computeIfAbsent(font, f -> new LinkedHashMap<>(256, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, Component> eldest) {
                return size() > MAX_CACHED_COMPONENTS_PER_FONT;
            }
        });
        Component c = per.get(text);
        if (c != null) return c;
        if (!isBundled(font)) {
            c = Component.literal(text);
            per.put(text, c);
            return c;
        }
        // Build the styled component directly. Serializing and decoding a tiny JSON
        // object for every new label was unnecessary CPU work on the first menu frame.
        String namespace = hasLyricsZymuFont(font) ? "lyricszymu" : NebulaClient.MOD_ID;
        c = Component.literal(text).withStyle(style ->
                style.withFont(new FontDescription.Resource(Identifier.fromNamespaceAndPath(namespace, font.id))));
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
