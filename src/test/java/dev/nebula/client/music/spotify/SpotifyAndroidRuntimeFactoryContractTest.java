package dev.nebula.client.music.spotify;

import java.nio.file.Files;
import java.nio.file.Path;

/** Desktop contract checks for explicit Android Spotify runtime composition. */
public final class SpotifyAndroidRuntimeFactoryContractTest {
    public static void main(String[] args) throws Exception {
        composesAllSpotifyAdaptersWithoutStartingPlatformResources();
        runtimeCloseOwnsOAuthShutdown();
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
