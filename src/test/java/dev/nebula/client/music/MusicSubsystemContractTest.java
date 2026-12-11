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

        AtomicInteger retryStops = new AtomicInteger();
        MusicSubsystem retryableShutdown = new MusicSubsystem(new MusicSubsystem.Backend() {
            @Override
            public void initialize() {
            }

            @Override
            public void shutdown() {
                if (retryStops.incrementAndGet() == 1) {
                    throw new IllegalStateException("temporary shutdown failure");
                }
            }
        });
        retryableShutdown.initialize();
        try {
            retryableShutdown.shutdown();
            throw new AssertionError("shutdown failure must propagate");
        } catch (IllegalStateException expected) {
            check("temporary shutdown failure".equals(expected.getMessage()),
                    "shutdown failure is propagated unchanged");
        }
        check(retryableShutdown.isInitialized(),
                "failed shutdown keeps subsystem active so cleanup can be retried");
        retryableShutdown.shutdown();
        check(!retryableShutdown.isInitialized(),
                "successful retry closes the subsystem");
        check(retryStops.get() == 2, "shutdown retry invokes backend cleanup again");
        retryableShutdown.shutdown();
        check(retryStops.get() == 2, "closed subsystem does not repeat backend cleanup");

        AtomicInteger startupAttempts = new AtomicInteger();
        AtomicInteger startupCleanup = new AtomicInteger();
        MusicSubsystem retryableStartup = new MusicSubsystem(new MusicSubsystem.Backend() {
            @Override
            public void initialize() {
                if (startupAttempts.incrementAndGet() == 1) {
                    throw new IllegalStateException("temporary startup failure");
                }
            }

            @Override
            public void shutdown() {
                startupCleanup.incrementAndGet();
            }
        });
        try {
            retryableStartup.initialize();
            throw new AssertionError("first startup attempt must fail");
        } catch (IllegalStateException expected) {
            check("temporary startup failure".equals(expected.getMessage()),
                    "startup failure is propagated unchanged");
        }
        check(startupCleanup.get() == 1, "failed startup attempts backend cleanup");
        check(!retryableStartup.isInitialized(), "failed startup leaves subsystem inactive");
        retryableStartup.initialize();
        check(retryableStartup.isInitialized(), "startup can be retried after cleanup");
        check(startupAttempts.get() == 2, "startup retry invokes backend again");
        retryableStartup.shutdown();

        AtomicInteger suppressedCleanupCalls = new AtomicInteger();
        MusicSubsystem cleanupFailure = new MusicSubsystem(new MusicSubsystem.Backend() {
            @Override
            public void initialize() {
                throw new IllegalArgumentException("primary startup failure");
            }

            @Override
            public void shutdown() {
                suppressedCleanupCalls.incrementAndGet();
                throw new IllegalStateException("secondary cleanup failure");
            }
        });
        try {
            cleanupFailure.initialize();
            throw new AssertionError("startup failure must propagate");
        } catch (IllegalArgumentException expected) {
            check(expected.getSuppressed().length == 1,
                    "cleanup failure is attached as suppressed");
            check("secondary cleanup failure".equals(
                    expected.getSuppressed()[0].getMessage()),
                    "suppressed cleanup failure remains inspectable");
        }
        check(suppressedCleanupCalls.get() == 1,
                "cleanup failure does not replace primary startup failure");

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
