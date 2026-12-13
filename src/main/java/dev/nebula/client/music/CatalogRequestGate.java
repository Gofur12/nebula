package dev.nebula.client.music;

/**
 * Monotonic generation gate for asynchronous catalog requests.
 *
 * <p>Starting any request, including a request that fails locally before
 * reaching the provider, invalidates callbacks from every earlier request.</p>
 */
public final class CatalogRequestGate {
    private long generation;

    public synchronized long begin() {
        return ++generation;
    }

    public synchronized long invalidate() {
        return ++generation;
    }

    public synchronized boolean isCurrent(long candidate) {
        return candidate == generation;
    }
}
