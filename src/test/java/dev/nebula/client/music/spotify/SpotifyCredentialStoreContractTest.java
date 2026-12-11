package dev.nebula.client.music.spotify;

/** Dependency-free contract checks for the Spotify credential-store boundary. */
public final class SpotifyCredentialStoreContractTest {
    private SpotifyCredentialStoreContractTest() {
    }

    public static void main(String[] args) {
        InMemorySpotifyCredentialStore store = new InMemorySpotifyCredentialStore();
        check(!store.load().isConnected(), "new store starts empty");

        SpotifyAuthState credentials = SpotifyAuthState.empty()
                .withTokenResponse("access", "refresh", true, 3600L, 1_000L);
        store.save(credentials);
        check(store.load() == credentials, "store returns the saved immutable state");
        check("refresh".equals(store.load().refreshToken()), "refresh token remains available in process");

        store.clear();
        check(!store.load().isConnected(), "clear removes refresh token");
        check(!store.load().hasUsableAccessToken(1_000L), "clear removes access token");

        InMemorySpotifyCredentialStore anotherStore = new InMemorySpotifyCredentialStore();
        check(!anotherStore.load().isConnected(), "credential stores are isolated");

        boolean rejectedNull = false;
        try {
            store.save(null);
        } catch (NullPointerException expected) {
            rejectedNull = true;
        }
        check(rejectedNull, "null state is rejected");

        System.out.println("Spotify credential-store contract checks passed.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
