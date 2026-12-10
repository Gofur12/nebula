package dev.nebula.client.music.youtube;

import java.io.IOException;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Cancellable YouTube resolve -> progressive HTTP -> incremental MP3 -> bounded PCM pipeline.
 *
 * Network and decode work never runs on Minecraft's render thread. PCM is delivered through a
 * bounded queue so a future Minecraft-owned audio consumer applies backpressure instead of
 * allowing a whole song to accumulate in memory. This class deliberately does not touch OpenAL.
 */
public final class YouTubePcmPipeline implements AutoCloseable {
    private static final int PCM_QUEUE_CAPACITY = 32;
    private static final long QUEUE_OFFER_TIMEOUT_MS = 100L;

    private final YouTubeAudioResolver resolver = new YouTubeAudioResolver();
    private final YouTubeAudioStreamClient streams = new YouTubeAudioStreamClient();
    private final ExecutorService decoder = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "Nebula-YouTube-MP3-Decode");
        thread.setDaemon(true);
        return thread;
    });
    private final ArrayBlockingQueue<PcmChunk> pcmQueue =
            new ArrayBlockingQueue<>(PCM_QUEUE_CAPACITY);
    private final AtomicLong generation = new AtomicLong();
    private final AtomicReference<Status> status =
            new AtomicReference<>(new Status(State.IDLE, "", "", 0L, 0L, 0, 0));
    private volatile boolean closed;
    private volatile YouTubeAudioStreamClient.StreamHandle activeStream;

    /** Starts a new selected track; any previous resolution, stream, or decode is invalidated. */
    public CompletableFuture<SessionInfo> start(String videoId) {
        if (closed) return CompletableFuture.failedFuture(
                new IllegalStateException("YouTube PCM pipeline is closed."));
        long token = generation.incrementAndGet();
        closeActiveStream();
        pcmQueue.clear();
        status.set(new Status(State.RESOLVING, videoId, "", 0L, 0L, 0, 0));

        return resolver.resolve(videoId).thenCompose(resolution -> {
            if (!isCurrent(token)) return CompletableFuture.failedFuture(
                    new IOException("YouTube audio preparation was cancelled."));
            if (!resolution.playableUrlAvailable()) {
                fail(token, resolution.error());
                return CompletableFuture.failedFuture(new IOException(resolution.error()));
            }
            if (!isMp3(resolution.mimeType())) {
                String error = "Resolved format is not MP3; this pipeline currently supports MP3 only.";
                fail(token, error);
                return CompletableFuture.failedFuture(new IOException(error));
            }
            status.set(new Status(State.OPENING_STREAM, videoId, "", 0L, 0L, 0, 0));
            return streams.open(resolution.url(), resolution.mimeType(), 0L).thenApply(open -> {
                if (!open.success()) {
                    fail(token, open.error());
                    throw new java.util.concurrent.CompletionException(new IOException(open.error()));
                }
                if (!isCurrent(token)) {
                    open.stream().close();
                    throw new java.util.concurrent.CompletionException(
                            new IOException("YouTube audio preparation was cancelled."));
                }
                activeStream = open.stream();
                status.set(new Status(State.DECODING, videoId, "", resolution.contentLength(),
                        0L, 0, 0));
                try {
                    decoder.execute(() -> decode(token, videoId, open.stream()));
                } catch (java.util.concurrent.RejectedExecutionException rejected) {
                    closeActiveStream();
                    throw new java.util.concurrent.CompletionException(rejected);
                }
                return new SessionInfo(token, videoId, resolution.mimeType(),
                        resolution.bitrate(), resolution.contentLength());
            });
        }).whenComplete((session, failure) -> {
            // Resolver and HTTP-open futures can fail before decode() is ever scheduled.
            // Publish those failures too, but never let an obsolete/cancelled generation
            // overwrite the state of the track that replaced it.
            if (failure != null && isCurrent(token)) {
                fail(token, safeMessage(failure));
            }
        });
    }

    private void decode(long token, String videoId,
                        YouTubeAudioStreamClient.StreamHandle stream) {
        try (stream) {
            YouTubeMp3PcmDecoder.DecodeResult result = YouTubeMp3PcmDecoder.decode(
                    stream.input(), () -> !isCurrent(token), (pcm, sampleRate, channels) -> {
                        PcmChunk chunk = new PcmChunk(token, pcm, sampleRate, channels);
                        while (isCurrent(token)) {
                            if (pcmQueue.offer(chunk)) {
                                updateDecoded(token, pcm.length);
                                return;
                            }
                            try {
                                Thread.sleep(QUEUE_OFFER_TIMEOUT_MS);
                            } catch (InterruptedException interrupted) {
                                Thread.currentThread().interrupt();
                                throw new IOException("YouTube PCM delivery was interrupted.", interrupted);
                            }
                        }
                        throw new IOException("YouTube PCM decode was cancelled.");
                    });
            if (isCurrent(token)) {
                status.updateAndGet(old -> new Status(State.FINISHED, videoId, "",
                        old.streamBytes(), old.decodedBytes(), result.sampleRate(),
                        result.channels()));
            }
        } catch (Exception failure) {
            if (isCurrent(token)) fail(token, safeMessage(failure));
        } finally {
            if (activeStream == stream) activeStream = null;
        }
    }

    private void updateDecoded(long token, int bytes) {
        if (isCurrent(token)) {
            status.updateAndGet(old -> isCurrent(token)
                    ? new Status(old.state(), old.videoId(), old.error(), old.streamBytes(),
                    old.decodedBytes() + bytes, old.sampleRate(), old.channels()) : old);
        }
    }

    private void fail(long token, String error) {
        if (isCurrent(token)) status.set(new Status(State.ERROR,
                status.get().videoId(), error, status.get().streamBytes(),
                status.get().decodedBytes(), status.get().sampleRate(),
                status.get().channels()));
    }

    /** Returns the next bounded PCM chunk, or null when no chunk is ready. */
    public PcmChunk poll() {
        PcmChunk chunk;
        while ((chunk = pcmQueue.poll()) != null) {
            if (chunk.generation() == generation.get()) return chunk;
        }
        return null;
    }

    /**
     * Waits for the next decoded PCM chunk for a dedicated audio-consumer thread.
     *
     * Unlike {@link #poll()}, this method applies backpressure without busy-spinning while the
     * decoder is producing data. It returns null only after the current generation reaches a
     * terminal state (or the waiting thread is interrupted). Never call it from the render thread.
     */
    public PcmChunk take() {
        while (!closed) {
            long currentGeneration = generation.get();
            try {
                PcmChunk chunk = pcmQueue.poll(QUEUE_OFFER_TIMEOUT_MS, TimeUnit.MILLISECONDS);
                if (chunk != null) {
                    if (chunk.generation() == generation.get()) return chunk;
                    continue;
                }
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                return null;
            }

            Status current = status.get();
            if (currentGeneration != generation.get()) return null;
            if (current.state() == State.FINISHED || current.state() == State.ERROR
                    || current.state() == State.IDLE || current.state() == State.CLOSED) {
                return null;
            }
        }
        return null;
    }

    /** Invalidates the active decoder and drops buffered PCM for the previous track. */
    public void cancel() {
        generation.incrementAndGet();
        closeActiveStream();
        pcmQueue.clear();
        status.set(new Status(State.IDLE, "", "", 0L, 0L, 0, 0));
    }

    public Status status() {
        return status.get();
    }

    private void closeActiveStream() {
        YouTubeAudioStreamClient.StreamHandle stream = activeStream;
        activeStream = null;
        if (stream != null) stream.close();
    }

    private boolean isCurrent(long token) {
        return !closed && generation.get() == token;
    }

    private static boolean isMp3(String mime) {
        if (mime == null) return false;
        String base = mime.split(";", 2)[0].trim().toLowerCase(java.util.Locale.ROOT);
        return base.equals("audio/mpeg") || base.equals("audio/mp3");
    }

    private static String safeMessage(Throwable failure) {
        Throwable cause = failure.getCause() == null ? failure : failure.getCause();
        String message = cause.getMessage();
        return message == null || message.isBlank()
                ? cause.getClass().getSimpleName() : message;
    }

    @Override
    public void close() {
        if (closed) return;
        closed = true;
        generation.incrementAndGet();
        closeActiveStream();
        pcmQueue.clear();
        streams.close();
        resolver.close();
        decoder.shutdownNow();
        try {
            decoder.awaitTermination(2, TimeUnit.SECONDS);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
        status.set(new Status(State.CLOSED, "", "", 0L, 0L, 0, 0));
    }

    public enum State { IDLE, RESOLVING, OPENING_STREAM, DECODING, FINISHED, ERROR, CLOSED }

    public record SessionInfo(long generation, String videoId, String mimeType,
                              int bitrate, long contentLength) {}

    public record Status(State state, String videoId, String error, long streamBytes,
                         long decodedBytes, int sampleRate, int channels) {
        public Status {
            error = error == null ? "" : error;
            videoId = videoId == null ? "" : videoId;
        }
    }

    public record PcmChunk(long generation, byte[] pcm16LittleEndian,
                           int sampleRate, int channels) {
        public PcmChunk {
            pcm16LittleEndian = pcm16LittleEndian == null
                    ? new byte[0] : pcm16LittleEndian.clone();
        }
        @Override
        public byte[] pcm16LittleEndian() {
            return pcm16LittleEndian.clone();
        }
    }
}
