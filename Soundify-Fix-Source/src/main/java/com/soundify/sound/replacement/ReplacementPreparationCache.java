package com.soundify.sound.replacement;

import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;

/** Non-blocking preparation cache. The caller owns the executor and playback lifecycle. */
public final class ReplacementPreparationCache {
    private final Executor executor;
    private final Path cacheDirectory;
    private volatile Generation generation;

    private static final class Generation {
        final ReplacementBindings bindings;
        final ConcurrentHashMap<Key, CompletableFuture<Path>> pending = new ConcurrentHashMap<>();
        Generation(ReplacementBindings bindings) { this.bindings = bindings; }
    }

    private record Key(String id, float start, float end, float fadeIn, float fadeOut) {}

    public ReplacementPreparationCache(ReplacementBindings bindings, Path cacheDirectory, Executor executor) {
        this.generation = new Generation(java.util.Objects.requireNonNull(bindings));
        this.cacheDirectory = java.util.Objects.requireNonNull(cacheDirectory);
        this.executor = java.util.Objects.requireNonNull(executor);
    }

    /** Replaces the snapshot; old work may finish but is never returned by the new generation. */
    public void reload(ReplacementBindings bindings) {
        generation = new Generation(java.util.Objects.requireNonNull(bindings));
    }

    /** Returns null when no binding exists. Failed preparations can be retried. */
    public CompletableFuture<Path> prepare(String id, float start, float end, float fadeIn, float fadeOut) {
        Generation current = generation;
        if (id == null || current.bindings.source(id) == null) return CompletableFuture.completedFuture(null);
        Key key = new Key(id, start, end, fadeIn, fadeOut);
        CompletableFuture<Path> future = current.pending.computeIfAbsent(key,
            k -> current.bindings.prepare(k.id(), cacheDirectory, k.start(), k.end(), k.fadeIn(), k.fadeOut(), executor));
        future.whenComplete((path, error) -> {
            if (error != null || path == null) current.pending.remove(key, future);
        });
        return future.copy();
    }
}
