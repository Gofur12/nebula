package dev.nebula.client.music;

import java.util.concurrent.atomic.AtomicInteger;

/** Contract checks for provider registration and Fabric client lifecycle wiring. */
public final class MusicRuntimeBootstrapContractTest {
    private MusicRuntimeBootstrapContractTest() {
    }

    public static void main(String[] args) {
        MusicRuntimeBootstrap bootstrap = new MusicRuntimeBootstrap();
        AtomicInteger starts = new AtomicInteger();
        AtomicInteger stops = new AtomicInteger();
        MusicSubsystem.Backend backend = new MusicSubsystem.Backend() {
            @Override public void initialize() { starts.incrementAndGet(); }
            @Override public void shutdown() { stops.incrementAndGet(); }
        };

        check(!bootstrap.initialize(), "startup without provider remains safely unconfigured");
        check(!bootstrap.isConfigured(), "no synthetic backend is created");
        check(bootstrap.installBackend(backend), "late provider registration is accepted");
        check(bootstrap.isActive(), "late provider is initialized immediately");
        check(starts.get() == 1, "late provider starts exactly once");
        check(!bootstrap.installBackend(backend), "duplicate provider is rejected");
        bootstrap.initialize();
        check(starts.get() == 1, "repeated startup is idempotent");
        bootstrap.shutdown();
        bootstrap.shutdown();
        check(stops.get() == 1, "shutdown closes provider exactly once");
        check(bootstrap.isStopped(), "shutdown is terminal");
        check(!bootstrap.installBackend(new MusicSubsystem.Backend() {
            @Override public void initialize() { }
            @Override public void shutdown() { }
        }), "provider cannot register after shutdown");

        MusicRuntimeBootstrap early = new MusicRuntimeBootstrap();
        AtomicInteger earlyStarts = new AtomicInteger();
        check(early.installBackend(new MusicSubsystem.Backend() {
            @Override public void initialize() { earlyStarts.incrementAndGet(); }
            @Override public void shutdown() { }
        }), "provider can register before startup");
        check(!early.isActive(), "pre-start registration does not initialize too early");
        check(early.initialize(), "startup initializes pre-registered provider");
        check(earlyStarts.get() == 1, "pre-registered provider starts once");
        early.shutdown();

        System.out.println("Music runtime bootstrap contract checks passed.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
