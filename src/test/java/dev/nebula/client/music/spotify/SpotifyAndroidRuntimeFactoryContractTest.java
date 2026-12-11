package dev.nebula.client.music.spotify;

import java.nio.file.Files;
import java.nio.file.Path;

/** Desktop contract checks for explicit Android Spotify runtime composition. */
public final class SpotifyAndroidRuntimeFactoryContractTest {
    public static void main(String[] args) throws Exception {
        composesAllSpotifyAdaptersWithoutStartingPlatformResources();
        runtimeCloseOwnsOAuthShutdown();
        backendReflectsExternallyClosedRuntime();
        musicSubsystemOwnsSpotifyRuntimeLifecycle();
        rejectsMissingHostInputs();
        System.out.println("Spotify Android runtime factory contract checks passed.");
    }

    private static void composesAllSpotifyAdaptersWithoutStartingPlatformResources() throws Exception {
        Path directory = Files.createTempDirectory("nebula-spotify-runtime-");
        try {
            Object injectedContext = new Object();
            SpotifyAndroidRuntimeFactory.RuntimeComponents runtime =
                    SpotifyAndroidRuntimeFactory.create(injectedContext, directory, "test-client-id");

            check(runtime.credentialStore() instanceof EncryptedFileSpotifyCredentialStore,
                    "runtime must use encrypted file-backed credentials");
            check(runtime.tokenService() != null, "token service must be composed");
            check(runtime.oauthCoordinator() != null, "OAuth coordinator must be composed");
            check(runtime.apiClient() != null, "authenticated API client must be composed");
            check(runtime.webApi() != null, "Spotify Web API operations must be composed");
            check(runtime.responseDecoder() != null, "response decoder must be composed");
            check(runtime.credentialVaultPath().startsWith(directory.toAbsolutePath().normalize()),
                    "credential vault must remain inside the injected private directory");
            check(!Files.exists(runtime.credentialVaultPath()),
                    "composition must not create or access the vault before credentials are used");
        } finally {
            try (var paths = Files.walk(directory)) {
                paths.sorted(java.util.Comparator.reverseOrder()).forEach(path -> {
                    try {
                        Files.deleteIfExists(path);
                    } catch (java.io.IOException failure) {
                        throw new java.io.UncheckedIOException(failure);
                    }
                });
            }
        }
    }

    private static void runtimeCloseOwnsOAuthShutdown() throws Exception {
        Path directory = Files.createTempDirectory("nebula-spotify-runtime-close-");
        try {
            SpotifyAndroidRuntimeFactory.RuntimeComponents runtime =
                    SpotifyAndroidRuntimeFactory.create(new Object(), directory, "test-client-id");
            runtime.close();
            runtime.close();
            check(runtime.oauthCoordinator().isClosed(),
                    "closing runtime must terminally close its OAuth coordinator");
            try {
                runtime.oauthCoordinator().authorize().join();
                throw new AssertionError("closed runtime must reject new authorization");
            } catch (java.util.concurrent.CompletionException expected) {
                check(expected.getCause() instanceof IllegalStateException,
                        "authorization after runtime close must fail with IllegalStateException");
            }
        } finally {
            try (var paths = Files.walk(directory)) {
                paths.sorted(java.util.Comparator.reverseOrder()).forEach(path -> {
                    try {
                        Files.deleteIfExists(path);
                    } catch (java.io.IOException failure) {
                        throw new java.io.UncheckedIOException(failure);
                    }
                });
            }
        }
    }


    private static void backendReflectsExternallyClosedRuntime() throws Exception {
        Path directory = Files.createTempDirectory("nebula-spotify-external-close-");
        try {
            SpotifyAndroidRuntimeFactory.RuntimeComponents runtime =
                    SpotifyAndroidRuntimeFactory.create(new Object(), directory, "test-client-id");
            SpotifyRuntimeBackend backend = new SpotifyRuntimeBackend(runtime);
            backend.initialize();
            check(backend.isInitialized(), "backend must report active before external close");

            runtime.close();
            check(!backend.isInitialized(),
                    "backend must report inactive when its owned OAuth runtime is externally closed");
            check(backend.isClosed(),
                    "backend must report closed when its owned OAuth runtime is externally closed");
            expectIllegalState(backend::webApi,
                    "externally closed runtime must not expose Spotify API operations");
            backend.shutdown();
            check(backend.isClosed(),
                    "backend shutdown must reconcile its state after external runtime close");
        } finally {
            try (var paths = Files.walk(directory)) {
                paths.sorted(java.util.Comparator.reverseOrder()).forEach(path -> {
                    try {
                        Files.deleteIfExists(path);
                    } catch (java.io.IOException failure) {
                        throw new java.io.UncheckedIOException(failure);
                    }
                });
            }
        }
    }

    private static void musicSubsystemOwnsSpotifyRuntimeLifecycle() throws Exception {
        Path directory = Files.createTempDirectory("nebula-spotify-subsystem-");
        try {
            SpotifyAndroidRuntimeFactory.RuntimeComponents runtime =
                    SpotifyAndroidRuntimeFactory.create(new Object(), directory, "test-client-id");
            SpotifyRuntimeBackend backend = new SpotifyRuntimeBackend(runtime);
            dev.nebula.client.music.MusicSubsystem subsystem =
                    new dev.nebula.client.music.MusicSubsystem(backend);

            subsystem.initialize();
            subsystem.initialize();
            check(subsystem.isInitialized(), "music subsystem must become active");
            check(backend.isInitialized(), "Spotify backend must reflect active lifecycle");
            check(backend.webApi() == runtime.webApi(),
                    "active backend must expose the composed Spotify Web API");
            check(backend.oauthCoordinator() == runtime.oauthCoordinator(),
                    "active backend must expose its owned OAuth coordinator");
            check(backend.tokenService() == runtime.tokenService(),
                    "active backend must expose its owned token service");

            subsystem.shutdown();
            subsystem.shutdown();
            check(!subsystem.isInitialized(), "music subsystem must become closed");
            check(backend.isClosed(), "Spotify backend must release its runtime");
            expectIllegalState(backend::webApi,
                    "closed backend must not expose Spotify operations");
            expectIllegalState(backend::oauthCoordinator,
                    "closed backend must not expose OAuth operations");
            expectIllegalState(backend::tokenService,
                    "closed backend must not expose token operations");
            check(runtime.oauthCoordinator().isClosed(),
                    "MusicSubsystem shutdown must close the Spotify OAuth coordinator");

            try {
                subsystem.initialize();
                throw new AssertionError("closed music subsystem must reject reinitialization");
            } catch (IllegalStateException expected) {
                // Expected terminal lifecycle behavior.
            }
        } finally {
            try (var paths = Files.walk(directory)) {
                paths.sorted(java.util.Comparator.reverseOrder()).forEach(path -> {
                    try {
                        Files.deleteIfExists(path);
                    } catch (java.io.IOException failure) {
                        throw new java.io.UncheckedIOException(failure);
                    }
                });
            }
        }
    }

    private static void expectIllegalState(ThrowingRunnable action, String message) {
        try {
            action.run();
            throw new AssertionError(message);
        } catch (IllegalStateException expected) {
            // Expected lifecycle guard.
        } catch (Exception failure) {
            throw new AssertionError("unexpected exception", failure);
        }
    }

    private static void rejectsMissingHostInputs() {
        expectFailure(() -> SpotifyAndroidRuntimeFactory.create(null, Path.of("."), "client"));
        expectFailure(() -> SpotifyAndroidRuntimeFactory.create(new Object(), null, "client"));
        expectFailure(() -> SpotifyAndroidRuntimeFactory.create(new Object(), Path.of("."), " "));
    }

    private static void expectFailure(ThrowingRunnable action) {
        try {
            action.run();
            throw new AssertionError("expected operation to fail");
        } catch (NullPointerException | IllegalArgumentException expected) {
            // Expected fail-closed behavior.
        } catch (Exception failure) {
            throw new AssertionError("unexpected exception", failure);
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    @FunctionalInterface
    private interface ThrowingRunnable {
        void run() throws Exception;
    }
}
