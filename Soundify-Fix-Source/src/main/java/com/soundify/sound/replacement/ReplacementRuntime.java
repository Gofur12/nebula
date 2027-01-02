package com.soundify.sound.replacement;

import com.google.gson.JsonElement;
import com.soundify.sound.catalog.SoundifyEvents;
import java.io.IOException;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.*;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;

public final class ReplacementRuntime {
    private static volatile Map<Identifier, String> variants = Map.of();
    private static volatile ReplacementPreparationCache cache;
    private ReplacementRuntime() {}
    public static void reload() {
        Path config = FabricLoader.getInstance().getConfigDir();
        try {
            ReplacementBindings bindings = ReplacementBindings.load(config.resolve("nebula-soundify-replacements.properties"));
            Map<Identifier, String> map = new HashMap<>();
            for (var event : SoundifyEvents.catalog().events().values()) {
                if (bindings.source(event.id()) == null) continue;
                for (JsonElement variant : event.sounds()) {
                    String name;
                    if (variant.isJsonPrimitive()) name = variant.getAsString();
                    else {
                        var obj = variant.getAsJsonObject();
                        if (!obj.has("name") || (obj.has("type") && "event".equals(obj.get("type").getAsString()))) continue;
                        name = obj.get("name").getAsString();
                    }
                    Identifier id = Identifier.tryParse(name);
                    if (id != null && id.getNamespace().equals("soundify-reborn"))
                        map.putIfAbsent(Identifier.fromNamespaceAndPath(id.getNamespace(), "sounds/" + id.getPath() + ".ogg"), event.id());
                }
            }
            cache = new ReplacementPreparationCache(bindings, config.resolve("nebula-soundify-cache"), ForkJoinPool.commonPool());
            variants = Map.copyOf(map);
        } catch (IOException | RuntimeException e) {
            System.getLogger("Nebula Soundify").log(System.Logger.Level.WARNING, "Cannot load replacement bindings", e);
            variants = Map.of();
        }
    }
    public static CompletableFuture<Path> prepare(Identifier id) {
        if (!com.soundify.config.SoundifyUiSettings.active()) return null;
        String event = variants.get(id);
        ReplacementPreparationCache current = cache;
        return event == null || current == null ? null : current.prepare(event, 0, 1, 0, 0);
    }
}
