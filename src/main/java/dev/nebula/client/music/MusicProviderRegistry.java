package dev.nebula.client.music;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Central provider registry; providers are registered once by Nebula lifecycle code. */
public final class MusicProviderRegistry implements AutoCloseable {
    private final Map<String, MusicPlaybackProvider> providers = new LinkedHashMap<>();
    private final MusicPlaybackState state = new MusicPlaybackState();
    private String selectedId = "";

    public synchronized boolean register(MusicPlaybackProvider provider) {
        if (provider == null || provider.id() == null || provider.id().isBlank()) return false;
        String key = provider.id().trim().toLowerCase(java.util.Locale.ROOT);
        if (providers.containsKey(key)) return false;
        providers.put(key, provider);
        if (selectedId.isEmpty()) selectedId = key;
        return true;
    }

    public synchronized List<String> providerIds() {
        return Collections.unmodifiableList(new ArrayList<>(providers.keySet()));
    }

    public synchronized boolean select(String id) {
        if (id == null) return false;
        String key = id.trim().toLowerCase(java.util.Locale.ROOT);
        if (!providers.containsKey(key)) return false;
        selectedId = key;
        state.setStatus("Selected " + providers.get(key).displayName());
        return true;
    }

    public synchronized MusicPlaybackProvider selected() {
        return providers.get(selectedId);
    }

    public MusicPlaybackState state() { return state; }

    public void pollSelected() {
        MusicPlaybackProvider provider;
        synchronized (this) { provider = providers.get(selectedId); }
        if (provider == null) {
            state.publish("", null, "No music provider registered");
            return;
        }
        try {
            if (!provider.isAvailable()) {
                state.publish(provider.id(), null, provider.displayName() + " is unavailable");
                return;
            }
            state.publish(provider.id(), provider.poll(), "Connected to " + provider.displayName());
        } catch (RuntimeException failure) {
            state.publish(provider.id(), null, "Provider error: " + failure.getClass().getSimpleName());
        }
    }

    @Override
    public synchronized void close() {
        for (MusicPlaybackProvider provider : providers.values()) {
            try { provider.close(); } catch (Exception ignored) {}
        }
        providers.clear();
        selectedId = "";
    }
}
