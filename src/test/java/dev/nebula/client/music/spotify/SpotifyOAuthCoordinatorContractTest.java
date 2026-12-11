package dev.nebula.client.music.spotify;

import java.net.URI;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;

/** Dependency-free contract checks for the Spotify OAuth coordinator. */
public final class SpotifyOAuthCoordinatorContractTest {
    public static void main(String[] args) throws Exception {
        completesAuthorizationAndCleansUp();
        preservesDenialWithoutTokenRequest();
        rejectsConcurrentAuthorization();
        closesListenerWhenBrowserLaunchFails();
        closesListenerWhenCallbackFails();
        rejectsBrokenCallbackListenerFactories();
        closeCancelsPendingAuthorization();
        closeIsIdempotentAndTerminal();
        System.out.println("Spotify OAuth coordinator contract checks passed.");
    }

    private static void completesAuthorizationAndCleansUp() throws Exception {
        Fixture f = new Fixture();
        CompletableFuture<SpotifyTokenService.Result> result = f.coordinator.authorize();
        check(f.opened != null && f.opened.toString().startsWith(SpotifyOAuthFlow.AUTHORIZE_ENDPOINT), "browser should receive PKCE authorization URI");
        f.callback.complete(new SpotifyOAuthFlow.CallbackResult(SpotifyOAuthFlow.CallbackStatus.AUTHORIZED, "one-time-code", ""));
        check(result.join().status() == SpotifyTokenService.Status.SUCCESS, "authorized callback should exchange");
        check(f.listener.closed, "listener should close after completion");
        check(!f.coordinator.isActive(), "coordinator should become idle");
        check(f.requests == 1, "one token request should be made");
    }

    private static void preservesDenialWithoutTokenRequest() {
        Fixture f = new Fixture();
        CompletableFuture<SpotifyTokenService.Result> result = f.coordinator.authorize();
        f.callback.complete(new SpotifyOAuthFlow.CallbackResult(SpotifyOAuthFlow.CallbackStatus.DENIED, "", "access_denied"));
        check(result.join().status() == SpotifyTokenService.Status.AUTHORIZATION_DENIED, "provider denial should be distinct");
        check(f.requests == 0, "denial must not exchange a token");
        check(f.listener.closed, "listener should close after denial");
    }

    private static void rejectsConcurrentAuthorization() {
        Fixture f = new Fixture();
        f.coordinator.authorize();
        check(f.coordinator.authorize().isCompletedExceptionally(), "overlapping authorization should be rejected");
    }

    private static void closesListenerWhenBrowserLaunchFails() {
        Fixture f = new Fixture();
        SpotifyOAuthCoordinator broken = new SpotifyOAuthCoordinator(new SpotifyOAuthFlow(), f.tokens,
                uri -> { throw new IllegalStateException("no browser"); }, session -> f.listener, "client", () -> 1000L);
        check(broken.authorize().isCompletedExceptionally(), "browser launch failure should propagate");
        check(f.listener.closed, "listener must close on browser failure");
        check(!broken.isActive(), "failed launch should release active guard");
    }

    private static void closesListenerWhenCallbackFails() {
        Fixture f = new Fixture();
        CompletableFuture<SpotifyTokenService.Result> result = f.coordinator.authorize();
        f.callback.completeExceptionally(new IllegalStateException("callback listener failed"));
        check(result.isCompletedExceptionally(), "callback failure should propagate");
        check(f.listener.closed, "listener should close after callback failure");
        check(!f.coordinator.isActive(), "callback failure should release active guard");
        check(f.requests == 0, "callback failure must not exchange a token");
    }

    private static void rejectsBrokenCallbackListenerFactories() {
        Fixture f = new Fixture();
        SpotifyOAuthCoordinator nullListener = new SpotifyOAuthCoordinator(new SpotifyOAuthFlow(), f.tokens,
                uri -> { }, session -> null, "client", () -> 1000L);
        check(nullListener.authorize().isCompletedExceptionally(), "null listener should fail");
        check(!nullListener.isActive(), "null listener failure should release active guard");

        SpotifyOAuthCoordinator nullFuture = new SpotifyOAuthCoordinator(new SpotifyOAuthFlow(), f.tokens,
                uri -> { }, session -> new SpotifyOAuthCoordinator.CallbackListener() {
                    @Override public CompletableFuture<SpotifyOAuthFlow.CallbackResult> result() { return null; }
                    @Override public void close() { }
                }, "client", () -> 1000L);
        check(nullFuture.authorize().isCompletedExceptionally(), "null callback future should fail");
        check(!nullFuture.isActive(), "null future failure should release active guard");
    }

    private static void closeCancelsPendingAuthorization() {
        Fixture f = new Fixture();
        CompletableFuture<SpotifyTokenService.Result> pending = f.coordinator.authorize();
        f.coordinator.close();
        check(pending.isCompletedExceptionally(), "close should complete pending authorization exceptionally");
        try {
            pending.join();
            throw new AssertionError("cancelled authorization must not complete normally");
        } catch (java.util.concurrent.CompletionException expected) {
            check(expected.getCause() instanceof CancellationException, "close should expose cancellation");
        }
        check(f.listener.closed, "close should release the callback listener");
        check(!f.coordinator.isActive(), "close should release active state");
        check(f.requests == 0, "closing before callback must not exchange a token");
        f.callback.complete(new SpotifyOAuthFlow.CallbackResult(SpotifyOAuthFlow.CallbackStatus.AUTHORIZED, "late", ""));
        check(f.requests == 0, "late callback after close must not exchange a token");
    }

    private static void closeIsIdempotentAndTerminal() {
        Fixture f = new Fixture();
        f.coordinator.close();
        f.coordinator.close();
        check(f.coordinator.isClosed(), "close should be terminal");
        check(f.coordinator.authorize().isCompletedExceptionally(), "closed coordinator must reject new authorization");
        check(!f.coordinator.isActive(), "closed coordinator stays inactive");
    }

    private static final class Fixture {
        URI opened;
        int requests;
        final CompletableFuture<SpotifyOAuthFlow.CallbackResult> callback = new CompletableFuture<>();
        final FakeListener listener = new FakeListener(callback);
        final SpotifyTokenService tokens = new SpotifyTokenService(new InMemorySpotifyCredentialStore(),
                (url, form) -> { requests++; return new SpotifyTokenService.HttpResult(200, "ok"); },
                body -> new SpotifyTokenService.TokenResponse("access", "refresh", true, 3600));
        final SpotifyOAuthCoordinator coordinator = new SpotifyOAuthCoordinator(new SpotifyOAuthFlow(), tokens,
                uri -> opened = uri, session -> listener, "client", () -> 1000L);
    }

    private static final class FakeListener implements SpotifyOAuthCoordinator.CallbackListener {
        final CompletableFuture<SpotifyOAuthFlow.CallbackResult> future;
        boolean closed;
        FakeListener(CompletableFuture<SpotifyOAuthFlow.CallbackResult> future) { this.future = future; }
        @Override public CompletableFuture<SpotifyOAuthFlow.CallbackResult> result() { return future; }
        @Override public void close() { closed = true; }
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
