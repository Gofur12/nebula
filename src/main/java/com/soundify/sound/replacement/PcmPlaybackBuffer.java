package com.soundify.sound.replacement;

import java.nio.ByteBuffer;
import java.util.Objects;
import javax.sound.sampled.AudioFormat;

/** Frame-aligned PCM reader for decoded replacement sounds. */
final class PcmPlaybackBuffer implements AutoCloseable {
    private final AudioFormat format;
    private final int frameSize;
    private final boolean looping;
    private byte[] data;
    private int offset;

    PcmPlaybackBuffer(DecodedAudioData decoded, boolean looping) {
        Objects.requireNonNull(decoded, "decoded");
        this.format = Objects.requireNonNull(decoded.format(), "format");
        this.frameSize = format.getFrameSize();
        if (frameSize <= 0) throw new IllegalArgumentException("Invalid PCM frame size");
        byte[] pcm = Objects.requireNonNull(decoded.pcmData(), "pcmData");
        if (pcm.length % frameSize != 0) throw new IllegalArgumentException("Incomplete PCM frame");
        this.data = pcm;
        this.looping = looping;
    }

    AudioFormat format() { return format; }

    /** Writes complete frames only; returns zero at EOF or when the destination is too small. */
    int read(ByteBuffer destination) {
        Objects.requireNonNull(destination, "destination");
        if (data == null || data.length == 0) return 0;
        int requested = destination.remaining() - destination.remaining() % frameSize;
        int written = 0;
        while (written < requested) {
            if (offset == data.length) {
                if (!looping) break;
                offset = 0;
            }
            int count = Math.min(requested - written, data.length - offset);
            destination.put(data, offset, count);
            offset += count;
            written += count;
        }
        return written;
    }

    @Override public void close() {
        data = null;
        offset = 0;
    }
}
