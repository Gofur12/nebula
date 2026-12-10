package dev.nebula.client.music.youtube;

import net.minecraft.client.sounds.AudioStream;

import javax.sound.sampled.AudioFormat;
import java.io.IOException;
import java.nio.ByteBuffer;

/**
 * Bridges the bounded JLayer PCM queue into Minecraft's AudioStream contract.
 * This object is read only by Minecraft's sound executor, never by the render thread.
 */
public final class YouTubePcmAudioStream implements AudioStream {
    private static final int MAX_READ_BYTES = 64 * 1024;

    private final YouTubePcmPipeline pipeline;
    private AudioFormat format;
    private byte[] pending = new byte[0];
    private int pendingOffset;
    private boolean closed;

    public YouTubePcmAudioStream(YouTubePcmPipeline pipeline) {
        this.pipeline = pipeline;
    }

    @Override
    public AudioFormat getFormat() {
        ensureFormat();
        return format;
    }

    @Override
    public ByteBuffer read(int requestedBytes) throws IOException {
        if (closed || requestedBytes <= 0) return ByteBuffer.allocateDirect(0);
        int capacity = Math.min(requestedBytes, MAX_READ_BYTES);
        ByteBuffer output = ByteBuffer.allocateDirect(capacity);
        while (output.hasRemaining() && !closed) {
            if (!YouTubeMinecraftAudioBridge.awaitPlayback()) break;
            if (pendingOffset >= pending.length) {
                YouTubePcmPipeline.PcmChunk next = takeChunk();
                if (next == null) {
                    YouTubeMinecraftAudioBridge.markPlaybackEnded(pipeline);
                    break;
                }
                validateFormat(next);
                pending = next.pcm16LittleEndian();
                applyVolume(pending, YouTubeMinecraftAudioBridge.volumePercent());
                pendingOffset = 0;
                if (pending.length == 0) continue;
            }
            int count = Math.min(output.remaining(), pending.length - pendingOffset);
            output.put(pending, pendingOffset, count);
            pendingOffset += count;
        }
        output.flip();
        return output;
    }

    private void ensureFormat() {
        if (format != null) return;
        try {
            YouTubePcmPipeline.PcmChunk first = takeChunk();
            if (first == null) throw new IllegalStateException(terminalMessage());
            configure(first);
            pending = first.pcm16LittleEndian();
            // The first chunk is consumed while Minecraft asks for the stream format,
            // before read() is called. Apply the same gain as every later chunk here too.
            applyVolume(pending, YouTubeMinecraftAudioBridge.volumePercent());
            pendingOffset = 0;
        } catch (IOException failure) {
            throw new IllegalStateException("Could not initialize YouTube PCM audio format.", failure);
        }
    }

    private YouTubePcmPipeline.PcmChunk takeChunk() throws IOException {
        if (closed) return null;
        try {
            YouTubePcmPipeline.PcmChunk chunk = pipeline.take();
            if (chunk == null) {
                YouTubePcmPipeline.Status status = pipeline.status();
                if (status.state() == YouTubePcmPipeline.State.ERROR) {
                    throw new IOException(status.error().isBlank()
                            ? "YouTube audio decoding failed." : status.error());
                }
            }
            return chunk;
        } catch (IllegalStateException failure) {
            throw new IOException("YouTube PCM pipeline is unavailable.", failure);
        }
    }

    private static void applyVolume(byte[] pcm, int percent) {
        if (percent >= 100) return;
        float gain = Math.max(0, percent) / 100.0f;
        // PCM is signed 16-bit little-endian; scale once when each chunk enters the stream.
        for (int i = 0; i + 1 < pcm.length; i += 2) {
            int sample = (short) ((pcm[i] & 0xFF) | (pcm[i + 1] << 8));
            int scaled = Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE,
                    Math.round(sample * gain)));
            pcm[i] = (byte) (scaled & 0xFF);
            pcm[i + 1] = (byte) ((scaled >>> 8) & 0xFF);
        }
    }

    private void configure(YouTubePcmPipeline.PcmChunk chunk) throws IOException {
        int rate = chunk.sampleRate();
        int channels = chunk.channels();
        if (rate < 8_000 || rate > 192_000 || channels < 1 || channels > 2) {
            throw new IOException("Unsupported YouTube PCM format: " + rate + " Hz / " + channels + " channels.");
        }
        format = new AudioFormat(AudioFormat.Encoding.PCM_SIGNED, rate, 16, channels,
                channels * 2, rate, false);
    }

    private void validateFormat(YouTubePcmPipeline.PcmChunk chunk) throws IOException {
        if (format == null) {
            configure(chunk);
            return;
        }
        if (format.getSampleRate() != chunk.sampleRate() || format.getChannels() != chunk.channels()) {
            throw new IOException("YouTube audio format changed during playback.");
        }
    }

    private String terminalMessage() {
        YouTubePcmPipeline.Status status = pipeline.status();
        return status.error().isBlank() ? "No PCM data was produced." : status.error();
    }

    @Override
    public void close() {
        closed = true;
        pending = new byte[0];
        pendingOffset = 0;
    }
}
