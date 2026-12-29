package com.soundify.sound.catalog;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

/** Soundify's bundled event IDs. Audio variants are resolved by Minecraft's resource manager. */
public final class SoundifyEvents {
    private static final String NAMESPACE = "soundify-reborn";
    private static volatile Map<String, SoundEvent> events = Map.of();
    private static volatile SoundifyResourceCatalog catalog;

    private SoundifyEvents() {}

    public static synchronized void initialize() {
        if (catalog != null) return;
        SoundifyResourceCatalog loaded;
        try (InputStream stream = SoundifyEvents.class.getResourceAsStream("/assets/soundify-reborn/sounds.json")) {
            loaded = SoundifyResourceCatalog.read(stream);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot load bundled Soundify catalog", e);
        }
        Map<String, SoundEvent> registered = new LinkedHashMap<>();
        for (String id : loaded.events().keySet()) {
            Identifier location = Identifier.fromNamespaceAndPath(NAMESPACE, id);
            SoundEvent event = BuiltInRegistries.SOUND_EVENT.getOptional(location).orElseGet(() ->
                    Registry.register(BuiltInRegistries.SOUND_EVENT, location, SoundEvent.createVariableRangeEvent(location)));
            registered.put(id, event);
        }
        events = Collections.unmodifiableMap(registered);
        catalog = loaded;
    }

    public static SoundEvent get(String id) { return events.get(id); }
    public static Map<String, SoundEvent> events() { return events; }
    public static SoundifyResourceCatalog catalog() { return catalog; }
}
