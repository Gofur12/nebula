package dev.nebula.client.music;

import java.util.concurrent.atomic.AtomicInteger;

/** Contract checks for the Nebula-owned music lifecycle boundary. */
public final class MusicSubsystemContractTest {
    private MusicSubsystemContractTest() {
    }

    public static void main(String[] args) {
        AtomicInteger starts = new AtomicInteger();
        AtomicInteger stops = new AtomicInteger();
        MusicSubsystem subsystem = new MusicSubsystem(new MusicSubsystem.Backend() {
            @Override
            public void initialize() {
                starts.incrementAndGet();
            }

            @Override
            public void shutdown() {
                stops.incrementAndGet();
            }
        });

        check(!subsystem.isInitialized(), "new subsystem is inactive");
        subsystem.initialize();
        subsystem.initialize();
        check(subsystem.isInitialized(), "initialize activates subsystem");
        check(starts.get() == 1, "initialize is idempotent");
        subsystem.shutdown();
        subsystem.shutdown();
        check(!subsystem.isInitialized(), "shutdown deactivates subsystem");
        check(stops.get() == 1, "shutdown is idempotent");
        expectIllegalState(subsystem::initialize);

        AtomicInteger cleanupCalls = new AtomicInteger();
        MusicSubsystem failed = new MusicSubsystem(new MusicSubsystem.Backend() {
            @Override
            public void initialize() {
                throw new IllegalStateException("startup failed");
            }

            @Override
            public void shutdown() {
                cleanupCalls.incrementAndGet();
            }
        });
        try {
            failed.initialize();
            throw new AssertionError("failed initialization must propagate");
        } catch (IllegalStateException expected) {
            check("startup failed".equals(expected.getMessage()), "original startup failure preserved");
        }
        check(cleanupCalls.get() == 1, "failed initialization attempts cleanup");
        check(!failed.isInitialized(), "failed initialization remains inactive");

        System.out.println("Music subsystem lifecycle contract checks passed.");
    }

    private static void expectIllegalState(Runnable action) {
        try {
            action.run();
            throw new AssertionError("closed subsystem must reject initialization");
        } catch (IllegalStateException expected) {
            // Expected terminal lifecycle state.
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
