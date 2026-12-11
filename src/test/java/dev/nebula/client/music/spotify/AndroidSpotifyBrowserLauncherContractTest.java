package dev.nebula.client.music.spotify;

import java.net.URI;

/** Desktop-runnable contract checks for the Android Spotify browser adapter. */
public final class AndroidSpotifyBrowserLauncherContractTest {
    public static void main(String[] args) throws Exception {
        launchesOnlyTheSpotifyAuthorizationEndpoint();
        rejectsUntrustedDestinationsBeforeLaunching();
        rejectsMissingAndroidContext();
        System.out.println("Android Spotify browser launcher contract checks passed.");
    }

    private static void launchesOnlyTheSpotifyAuthorizationEndpoint() throws Exception {
        Object context = new Object();
        FakeBridge bridge = new FakeBridge();
        AndroidSpotifyBrowserLauncher launcher = new AndroidSpotifyBrowserLauncher(context, bridge);
        URI uri = URI.create("https://accounts.spotify.com/authorize?client_id=test&state=abc");
        launcher.open(uri);
        check(bridge.createdUri.equals(uri.toASCIIString()), "the exact authorization URI should be passed");
        check(bridge.flagged, "browser intent should carry NEW_TASK for host/application contexts");
        check(bridge.context == context, "the injected Android context should be used");
        check(bridge.launched == bridge.intent, "the created intent should be launched");
    }

    private static void rejectsUntrustedDestinationsBeforeLaunching() {
        FakeBridge bridge = new FakeBridge();
        AndroidSpotifyBrowserLauncher launcher = new AndroidSpotifyBrowserLauncher(new Object(), bridge);
        expectFailure(() -> launcher.open(URI.create("https://evil.example/authorize?code=x")));
        expectFailure(() -> launcher.open(URI.create("http://accounts.spotify.com/authorize?code=x")));
        expectFailure(() -> launcher.open(URI.create("https://accounts.spotify.com.evil.example/authorize?x=1")));
        check(bridge.createdUri == null && bridge.launched == null,
                "invalid destinations must never reach Android intent creation or launch");
    }

    private static void rejectsMissingAndroidContext() {
        expectFailure(() -> new AndroidSpotifyBrowserLauncher(null, new FakeBridge()));
    }

    private static void expectFailure(ThrowingRunnable action) {
        try {
            action.run();
            throw new AssertionError("expected operation to fail");
        } catch (IllegalArgumentException | NullPointerException expected) {
            // Expected fail-closed behavior.
        } catch (Exception exception) {
            throw new AssertionError("unexpected exception", exception);
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    @FunctionalInterface
    private interface ThrowingRunnable {
        void run() throws Exception;
    }

    private static final class FakeBridge implements AndroidSpotifyBrowserLauncher.AndroidBridge {
        String createdUri;
        Object intent;
        Object context;
        Object launched;
        boolean flagged;

        @Override public Object createViewIntent(String uri) {
            createdUri = uri;
            return intent = new Object();
        }
        @Override public void addNewTaskFlag(Object intent) { flagged = true; }
        @Override public void startActivity(Object context, Object intent) {
            this.context = context;
            this.launched = intent;
        }
    }
}
