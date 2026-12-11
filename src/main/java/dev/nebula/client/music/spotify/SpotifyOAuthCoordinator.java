package dev.nebula.client.music.spotify;

import java.net.URI;
import java.util.Objects;
import java.util.concurrent.CancellationException;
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
public final class SpotifyOAuthCoordinator implements AutoCloseable {
    private final SpotifyOAuthFlow flow;
    private final SpotifyTokenService tokenService;
    private final BrowserLauncher browserLauncher;
    private final CallbackServerFactory callbackServerFactory;
    private final String clientId;
    private final LongSupplier clock;
    private final AtomicBoolean active = new AtomicBoolean();
    private volatile boolean closed;
    private CallbackListener currentListener;
    private CompletableFuture<SpotifyTokenService.Result> currentCompletion;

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
        if (closed) return CompletableFuture.failedFuture(new IllegalStateException("Spotify OAuth coordinator is closed"));
        if (!active.compareAndSet(false, true)) {
            return CompletableFuture.failedFuture(
                    new IllegalStateException("A Spotify authorization attempt is already active"));
        }

        final SpotifyOAuthFlow.Session session;
        CallbackListener openedListener = null;
        CompletableFuture<SpotifyOAuthFlow.CallbackResult> callbackFuture;
        CompletableFuture<SpotifyTokenService.Result> completed = new CompletableFuture<>();
        try {
            if (closed) throw new IllegalStateException("Spotify OAuth coordinator is closed");
            session = flow.begin(clientId);
            openedListener = Objects.requireNonNull(callbackServerFactory.open(session),
                    "callbackServerFactory returned null");
            callbackFuture = Objects.requireNonNull(openedListener.result(),
                    "callback listener returned null future");
            synchronized (this) {
                if (closed) throw new IllegalStateException("Spotify OAuth coordinator is closed");
                currentListener = openedListener;
                currentCompletion = completed;
            }
            browserLauncher.open(session.authorizationUri());
        } catch (Exception failure) {
            closeQuietly(openedListener, failure);
            synchronized (this) {
                if (currentListener == openedListener) {
                    currentListener = null;
                    currentCompletion = null;
                }
            }
            active.set(false);
            return CompletableFuture.failedFuture(failure);
        }
        final CallbackListener listener = openedListener;

        callbackFuture.whenComplete((callback, callbackFailure) -> {
            try {
                // The completion monitor is the ownership gate: either this
                // callback claims it first and finishes token exchange, or
                // close() claims it first and cancellation prevents the exchange.
                synchronized (completed) {
                    if (completed.isDone()) return;
                    if (callbackFailure != null) {
                        completed.completeExceptionally(callbackFailure);
                    } else {
                        completed.complete(tokenService.exchangeCallback(
                                callback, session, clientId, clock.getAsLong()));
                    }
                }
            } catch (Exception failure) {
                synchronized (completed) {
                    completed.completeExceptionally(failure);
                }
            } finally {
                synchronized (this) {
                    if (currentListener == listener) {
                        currentListener = null;
                        currentCompletion = null;
                    }
                }
                closeQuietly(listener, null);
                active.set(false);
            }
        });
        return completed;
    }

    /** Cancels an in-flight authorization and permanently closes this coordinator. */
    @Override
    public void close() {
        CallbackListener listener;
        CompletableFuture<SpotifyTokenService.Result> completion;
        synchronized (this) {
            if (closed) return;
            closed = true;
            listener = currentListener;
            completion = currentCompletion;
            currentListener = null;
            currentCompletion = null;
        }
        if (completion != null) {
            // Use the same gate as callback processing so cancellation and token
            // exchange have a deterministic winner. If the callback claimed the
            // gate first, close waits for that exchange to finish before returning.
            synchronized (completion) {
                completion.completeExceptionally(
                        new CancellationException("Spotify authorization was cancelled"));
            }
        }
        closeQuietly(listener, null);
        active.set(false);
    }

    public boolean isActive() {
        return active.get();
    }

    public boolean isClosed() {
        return closed;
    }

    private static void closeQuietly(CallbackListener listener, Exception originalFailure) {
        if (listener == null) return;
        try {
            listener.close();
        } catch (RuntimeException cleanupFailure) {
            if (originalFailure != null) originalFailure.addSuppressed(cleanupFailure);
        }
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
