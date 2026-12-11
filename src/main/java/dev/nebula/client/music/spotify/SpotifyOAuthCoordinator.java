package dev.nebula.client.music.spotify;

import java.net.URI;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.LongSupplier;

/**
 * Coordinates the platform-neutral Spotify PKCE flow with an injected browser
 * launcher and one-shot loopback callback listener.
 *
 * <p>Android/Zalith integrations provide the browser launcher; this class does
 * not depend on AWT, Fabric, or Android APIs.</p>
 */
public final class SpotifyOAuthCoordinator {
    private final SpotifyOAuthFlow flow;
    private final SpotifyTokenService tokenService;
    private final BrowserLauncher browserLauncher;
    private final CallbackServerFactory callbackServerFactory;
    private final String clientId;
    private final LongSupplier clock;
    private final AtomicBoolean active = new AtomicBoolean();

    public SpotifyOAuthCoordinator(
            SpotifyOAuthFlow flow,
            SpotifyTokenService tokenService,
            BrowserLauncher browserLauncher,
            CallbackServerFactory callbackServerFactory,
            String clientId,
            LongSupplier clock) {
        this.flow = Objects.requireNonNull(flow, "flow");
        this.tokenService = Objects.requireNonNull(tokenService, "tokenService");
        this.browserLauncher = Objects.requireNonNull(browserLauncher, "browserLauncher");
        this.callbackServerFactory = Objects.requireNonNull(callbackServerFactory, "callbackServerFactory");
        if (clientId == null || clientId.isBlank()) throw new IllegalArgumentException("clientId must not be blank");
        this.clientId = clientId;
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /** Starts one authorization attempt; overlapping attempts are rejected. */
    public CompletableFuture<SpotifyTokenService.Result> authorize() {
        if (!active.compareAndSet(false, true)) {
            return CompletableFuture.failedFuture(
                    new IllegalStateException("A Spotify authorization attempt is already active"));
        }

        final SpotifyOAuthFlow.Session session;
        CallbackListener openedListener = null;
        CompletableFuture<SpotifyOAuthFlow.CallbackResult> callbackFuture;
        try {
            session = flow.begin(clientId);
            openedListener = Objects.requireNonNull(callbackServerFactory.open(session),
                    "callbackServerFactory returned null");
            callbackFuture = Objects.requireNonNull(openedListener.result(),
                    "callback listener returned null future");
            browserLauncher.open(session.authorizationUri());
        } catch (Exception failure) {
            if (openedListener != null) {
                try {
                    openedListener.close();
                } catch (RuntimeException cleanupFailure) {
                    failure.addSuppressed(cleanupFailure);
                }
            }
            active.set(false);
            return CompletableFuture.failedFuture(failure);
        }
        final CallbackListener listener = openedListener;

        CompletableFuture<SpotifyTokenService.Result> completed = new CompletableFuture<>();
        callbackFuture.whenComplete((callback, callbackFailure) -> {
            try {
                if (callbackFailure != null) {
                    completed.completeExceptionally(callbackFailure);
                } else {
                    completed.complete(tokenService.exchangeCallback(
                            callback, session, clientId, clock.getAsLong()));
                }
            } catch (Exception failure) {
                completed.completeExceptionally(failure);
            } finally {
                try {
                    listener.close();
                } finally {
                    active.set(false);
                }
            }
        });
        return completed;
    }

    public boolean isActive() {
        return active.get();
    }

    @FunctionalInterface
    public interface BrowserLauncher {
        void open(URI authorizationUri) throws Exception;
    }

    @FunctionalInterface
    public interface CallbackServerFactory {
        CallbackListener open(SpotifyOAuthFlow.Session session) throws Exception;
    }

    public interface CallbackListener extends AutoCloseable {
        CompletableFuture<SpotifyOAuthFlow.CallbackResult> result();
        @Override void close();
    }

    /** Production adapter factory for the fixed Spotify-registered loopback URI. */
    public static CallbackServerFactory loopback() {
        return session -> {
            LoopbackSpotifyOAuthCallbackServer server = new LoopbackSpotifyOAuthCallbackServer(session);
            return new CallbackListener() {
                @Override public CompletableFuture<SpotifyOAuthFlow.CallbackResult> result() {
                    return server.result();
                }
                @Override public void close() {
                    server.close();
                }
            };
        };
    }
}
