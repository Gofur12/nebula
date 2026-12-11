package dev.nebula.client.music;

import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * Routes callbacks onto the host's client thread without owning a thread itself.
 *
 * <p>The host supplies its native executor and thread check. For Fabric/Minecraft,
 * these can be backed by {@code MinecraftClient.execute} and
 * {@code MinecraftClient.isOnThread}. Calls already on the client thread execute
 * inline; calls from worker threads are queued exactly once.</p>
 */
public final class ClientThreadDispatcher {
    private final Executor clientExecutor;
    private final BooleanSupplier isClientThread;

    public ClientThreadDispatcher(Executor clientExecutor, BooleanSupplier isClientThread) {
        this.clientExecutor = Objects.requireNonNull(clientExecutor, "clientExecutor");
        this.isClientThread = Objects.requireNonNull(isClientThread, "isClientThread");
    }

    /**
     * Runs immediately when already on the client thread, otherwise submits once
     * to the host executor. Executor rejection is intentionally propagated.
     */
    public void execute(Runnable callback) {
        Objects.requireNonNull(callback, "callback");
        if (isClientThread.getAsBoolean()) {
            callback.run();
        } else {
            clientExecutor.execute(callback);
        }
    }

    /**
     * Creates a callback suitable for APIs that accept a plain Runnable.
     * The returned callback always passes through this dispatcher's thread check.
     */
    public Runnable wrap(Runnable callback) {
        Objects.requireNonNull(callback, "callback");
        return () -> execute(callback);
    }

    /**
     * Creates a value-carrying callback suitable for provider/search completions.
     * The value is captured unchanged and delivered on the client thread.
     */
    public <T> Consumer<T> wrapValue(Consumer<T> callback) {
        Objects.requireNonNull(callback, "callback");
        return value -> execute(() -> callback.accept(value));
    }
}
