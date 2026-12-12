package dev.nebula.client.music;

import java.util.Arrays;
import java.util.Objects;

/**
 * Immutable, sequence-aware cover-art publication point.
 *
 * <p>Source-owned cover buffers are copied once when their sequence changes;
 * UI consumers never retain or mutate LyricsZymu's byte array.</p>
 */
public final class ArtworkSnapshotStore {
    public static final Snapshot EMPTY = new Snapshot(-1L, new byte[0]);

    private volatile Snapshot current = EMPTY;

    public void publish(long sequence, byte[] sourceBytes) {
        Objects.requireNonNull(sourceBytes, "sourceBytes");
        if (sequence < 0L || sourceBytes.length == 0) {
            clear();
            return;
        }
        Snapshot previous = current;
        if (previous.sequence() == sequence) {
            return;
        }
        current = new Snapshot(sequence, sourceBytes);
    }

    public Snapshot current() {
        return current;
    }

    public void clear() {
        current = EMPTY;
    }

    public record Snapshot(long sequence, byte[] bytes) {
        public Snapshot {
            bytes = bytes == null ? new byte[0] : Arrays.copyOf(bytes, bytes.length);
        }

        @Override
        public byte[] bytes() {
            return Arrays.copyOf(bytes, bytes.length);
        }

        public boolean isPresent() {
            return sequence >= 0L && bytes.length > 0;
        }
    }
}
