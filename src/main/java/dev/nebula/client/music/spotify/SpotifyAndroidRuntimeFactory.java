package dev.nebula.client.music.spotify;

import java.nio.file.Path;
import java.util.Objects;

/**
 * Explicit composition root for Spotify's Android/Zalith runtime adapters.
 *
 * <p>The host supplies the Android Context, app-private data directory, and
 * Spotify application client ID. No Android Activity lookup, insecure
 * credential fallback, default client ID, Fabric registration, or UI
 * construction is performed here.</p>
 *
 * <p>Creating this factory does not touch Android Keystore or start a socket.
 * The secure key is loaded only when the credential store is used, and the
 * loopback listener is opened only when the user starts authorization.</p>
 */
public final class SpotifyAndroidRuntimeFactory {
    private static final String VAULT_DIRECTORY = "nebula";
    private static final String VAULT_FILE = "spotify-credentials.vault";

    private SpotifyAndroidRuntimeFactory() {
    }

    /**
     * Composes the production Spotify adapters for an Android host.
     *
     * @param androidContext an application or activity Context supplied by the host
     * @param appPrivateDataDirectory the host's private files directory
     * @param spotifyClientId the registered Spotify application client ID
     */
    public static RuntimeComponents create(
            Object androidContext,
            Path appPrivateDataDirectory,
            String spotifyClientId) {
        Objects.requireNonNull(androidContext, "androidContext");
        Objects.requireNonNull(appPrivateDataDirectory, "appPrivateDataDirectory");
        if (spotifyClientId == null || spotifyClientId.isBlank()) {
            throw new IllegalArgumentException("Spotify client ID must not be blank");
        }

        Path privateDirectory = appPrivateDataDirectory.toAbsolutePath().normalize();
        Path vaultPath = privateDirectory.resolve(VAULT_DIRECTORY)
                .resolve(VAULT_FILE).normalize();
        if (!vaultPath.startsWith(privateDirectory)) {
            throw new IllegalArgumentException("Spotify vault path escaped app-private storage");
        }

        SpotifyCredentialStore credentialStore = new EncryptedFileSpotifyCredentialStore(
                vaultPath, new AndroidKeystoreSpotifyCredentialKeyProvider());
        SpotifyTokenService tokenService = new SpotifyTokenService(
                credentialStore,
                new SpotifyHttpTokenTransport(),
                new SpotifyTokenResponseJsonDecoder());

        SpotifyOAuthCoordinator oauthCoordinator = new SpotifyOAuthCoordinator(
                new SpotifyOAuthFlow(),
                tokenService,
                new AndroidSpotifyBrowserLauncher(androidContext),
                SpotifyOAuthCoordinator.loopback(),
                spotifyClientId,
                System::currentTimeMillis);

        SpotifyApiClient apiClient = new SpotifyApiClient(
                tokenService, new SpotifyApiHttpTransport());
        SpotifyWebApi webApi = new SpotifyWebApi(apiClient, spotifyClientId);

        return new RuntimeComponents(
                credentialStore,
                tokenService,
                oauthCoordinator,
                apiClient,
                webApi,
                new SpotifyResponseJsonDecoder(),
                vaultPath);
    }

    /**
     * Immutable set of production Spotify components owned by the host runtime.
     * Closing it cancels pending authorization and releases its callback listener.
     */
    public record RuntimeComponents(
            SpotifyCredentialStore credentialStore,
            SpotifyTokenService tokenService,
            SpotifyOAuthCoordinator oauthCoordinator,
            SpotifyApiClient apiClient,
            SpotifyWebApi webApi,
            SpotifyResponseJsonDecoder responseDecoder,
            Path credentialVaultPath) implements AutoCloseable {
        public RuntimeComponents {
            Objects.requireNonNull(credentialStore, "credentialStore");
            Objects.requireNonNull(tokenService, "tokenService");
            Objects.requireNonNull(oauthCoordinator, "oauthCoordinator");
            Objects.requireNonNull(apiClient, "apiClient");
            Objects.requireNonNull(webApi, "webApi");
            Objects.requireNonNull(responseDecoder, "responseDecoder");
            Objects.requireNonNull(credentialVaultPath, "credentialVaultPath");
        }

        /** Terminal, idempotent shutdown for the resources currently owned here. */
        @Override
        public void close() {
            oauthCoordinator.close();
        }
    }
}
