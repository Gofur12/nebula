package com.soundify.sound.replacement;

import com.soundify.sound.catalog.SoundifyEvents;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/** Immutable snapshot of local replacement bindings. Preparation must run off the render thread. */
public final class ReplacementBindings {
    private final Map<String, Path> files;

    private ReplacementBindings(Map<String, Path> files) {
        this.files = Map.copyOf(files);
    }

    /** Properties keys are Soundify event IDs; relative paths resolve beside the file. */
    public static ReplacementBindings load(Path propertiesFile) throws IOException {
        Path file = propertiesFile.toAbsolutePath().normalize();
        if (!Files.isRegularFile(file)) return new ReplacementBindings(Map.of());
        Properties properties = new Properties();
        try (InputStream in = Files.newInputStream(file)) { properties.load(in); }
        Map<String, Path> result = new HashMap<>();
        for (String id : properties.stringPropertyNames()) {
            if (SoundifyEvents.get(id) == null) continue;
            String value = properties.getProperty(id).trim();
            if (value.isEmpty()) continue;
            try {
                Path source = file.getParent().resolve(value).normalize();
                if (ReplacementFileScanner.supportedExtension(source) && Files.isRegularFile(source)
                        && Files.isReadable(source)) result.put(id, source);
            } catch (java.nio.file.InvalidPathException ignored) { }
        }
        return new ReplacementBindings(result);
    }

    public Path source(String eventId) { return files.get(eventId); }

    /** WAV only until additional decoders are available. Never blocks the caller. */
    public CompletableFuture<Path> prepare(String eventId, Path cache, float start, float end,
            float fadeIn, float fadeOut, Executor executor) {
        Path source = source(eventId);
        if (source == null) return CompletableFuture.completedFuture(null);
        return CompletableFuture.supplyAsync(() -> {
            try {
                return ReplacementAudioPreparer.prepare(source, cache, start, end, fadeIn, fadeOut);
            } catch (IOException e) {
                throw new java.util.concurrent.CompletionException(e);
            }
        }, executor);
    }
}
