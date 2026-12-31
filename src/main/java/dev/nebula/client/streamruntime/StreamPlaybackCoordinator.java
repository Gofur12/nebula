package dev.nebula.client.streamruntime;

import java.util.Objects;

/**
 * Staged request playback state machine. Call on the client thread.
 * The future music adapter resolves/starts tracks outside this class and reports
 * completion with the returned token. No legacy bridge or audio dependency.
 */
public final class StreamPlaybackCoordinator {
    public record Ticket(long token, QueueEntry entry) {}
    private final StreamRequestQueue queue;
    private final StreamFeedbackQueue feedback;
    private final StreamVoteSkip votes = new StreamVoteSkip();
    private long generation;
    private Ticket loading;
    private Ticket playing;

    public StreamPlaybackCoordinator(StreamRequestQueue queue, StreamFeedbackQueue feedback) {
        this.queue = Objects.requireNonNull(queue);
        this.feedback = Objects.requireNonNull(feedback);
    }

    /** Reserve at most one request while the adapter resolves it asynchronously. */
    public synchronized Ticket beginNext() {
        if (loading != null || playing != null) return null;
        QueueEntry entry = queue.poll();
        if (entry == null) return null;
        loading = new Ticket(++generation, entry);
        return loading;
    }

    /** Ignore stale callbacks after stop, skip or a newer request. */
    public synchronized boolean started(long token, String title) {
        if (loading == null || loading.token() != token) return false;
        playing = loading;
        loading = null;
        votes.reset(Long.toString(token));
        QueueEntry entry = playing.entry();
        feedback.offer(new StreamFeedbackQueue.Feedback(StreamFeedbackQueue.Kind.NOW_PLAYING,
                entry.platform(), entry.requesterUsername(),
                title == null || title.isBlank() ? entry.query() : title, "", System.currentTimeMillis()));
        return true;
    }

    /** Release a failed resolution so the caller may try the next queued request. */
    public synchronized boolean failed(long token, String reason) {
        if (loading == null || loading.token() != token) return false;
        QueueEntry entry = loading.entry();
        loading = null;
        feedback.offer(new StreamFeedbackQueue.Feedback(StreamFeedbackQueue.Kind.NOT_FOUND,
                entry.platform(), entry.requesterUsername(), entry.query(), reason, System.currentTimeMillis()));
        return true;
    }

    /** Only the matching playback generation may finish the active request. */
    public synchronized boolean finished(long token) {
        if (playing == null || playing.token() != token) return false;
        playing = null;
        votes.reset("");
        return true;
    }

    /** Release a failed or externally interrupted request without touching other audio. */
    public synchronized boolean endedEarly(long token, String reason) {
        if (playing == null || playing.token() != token) return false;
        QueueEntry entry = playing.entry();
        playing = null;
        votes.reset("");
        feedback.offer(new StreamFeedbackQueue.Feedback(StreamFeedbackQueue.Kind.INFO,
                entry.platform(), entry.requesterUsername(), entry.query(), reason, System.currentTimeMillis()));
        return true;
    }

    /** A vote is counted once per platform identity for the active request. */
    public synchronized boolean voteSkip(StreamEventBus.Platform platform, String user, int threshold) {
        if (playing == null || platform == null || user == null || user.isBlank() || threshold < 2)
            return false;
        String key = platform.name() + "|" + user.trim().toLowerCase(java.util.Locale.ROOT);
        return votes.vote(Long.toString(playing.token()), key) >= threshold;
    }

    public synchronized Ticket loading() { return loading; }
    public synchronized Ticket playing() { return playing; }

    /** Invalidate outstanding asynchronous callbacks; does not stop the audio device. */
    public synchronized void reset() {
        generation++;
        loading = null;
        playing = null;
        votes.reset("");
    }
}
