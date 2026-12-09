package dev.nebula.client.music.youtube;

import javazoom.jl.decoder.Bitstream;
import javazoom.jl.decoder.BitstreamException;
import javazoom.jl.decoder.Decoder;
import javazoom.jl.decoder.DecoderException;
import javazoom.jl.decoder.Header;
import javazoom.jl.decoder.SampleBuffer;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BooleanSupplier;

/**
 * Incremental MP3-to-PCM adapter based on the JLayer decode path used by LyricsZymu.
 *
 * It emits one bounded PCM chunk per MPEG frame and deliberately owns no audio device,
 * OpenAL state, game thread, or whole-track buffer. The supplied InputStream is closed
 * when decoding ends or fails. The caller should run this method on a worker thread.
 */
public final class YouTubeMp3PcmDecoder {
    private YouTubeMp3PcmDecoder() {}

    /**
     * Decode MP3 frames from a progressive stream.
     *
     * @param input progressive MP3 stream; ownership transfers to this decoder
     * @param cancelled cancellation signal checked between frames
     * @param sink receives signed 16-bit little-endian PCM chunks
     */
    public static DecodeResult decode(InputStream input, BooleanSupplier cancelled, PcmSink sink)
            throws IOException {
        Objects.requireNonNull(input, "input");
        Objects.requireNonNull(cancelled, "cancelled");
        Objects.requireNonNull(sink, "sink");

        Bitstream bitstream = new Bitstream(input);
        long frames = 0L;
        long pcmSamples = 0L;
        int sampleRate = 0;
        int channels = 0;
        boolean wasCancelled = false;

        try {
            Decoder decoder = new Decoder();
            while (true) {
                if (cancelled.getAsBoolean()) {
                    wasCancelled = true;
                    break;
                }

                final Header header;
                try {
                    header = bitstream.readFrame();
                } catch (BitstreamException failure) {
                    throw new IOException("Could not read an MP3 frame.", failure);
                }
                if (header == null) break;

                try {
                    final SampleBuffer decoded;
                    try {
                        decoded = (SampleBuffer) decoder.decodeFrame(header, bitstream);
                    } catch (DecoderException failure) {
                        throw new IOException("Could not decode an MP3 frame.", failure);
                    }

                    sampleRate = decoder.getOutputFrequency();
                    channels = decoder.getOutputChannels();
                    if (sampleRate < 8_000 || sampleRate > 192_000
                            || channels < 1 || channels > 2) {
                        throw new IOException("MP3 decoder returned an unsupported PCM format.");
                    }

                    short[] samples = decoded.getBuffer();
                    int sampleCount = decoded.getBufferLength();
                    if (sampleCount <= 0 || sampleCount > samples.length) continue;

                    // One MPEG frame is bounded by JLayer's SampleBuffer (normally <= 2304 samples).
                    byte[] pcm = new byte[sampleCount * 2];
                    for (int i = 0, out = 0; i < sampleCount; i++) {
                        short value = samples[i];
                        pcm[out++] = (byte) (value & 0xff);
                        pcm[out++] = (byte) ((value >>> 8) & 0xff);
                    }
                    sink.accept(pcm, sampleRate, channels);
                    frames++;
                    pcmSamples += sampleCount;
                } finally {
                    bitstream.closeFrame();
                }
            }
        } finally {
            try {
                bitstream.close();
            } catch (BitstreamException closeFailure) {
                // Preserve the original decode/sink failure; stream closure was attempted.
            }
        }

        return new DecodeResult(frames, pcmSamples, sampleRate, channels, wasCancelled);
    }

    @FunctionalInterface
    public interface PcmSink {
        void accept(byte[] pcm16LittleEndian, int sampleRate, int channels) throws IOException;
    }

    public record DecodeResult(long decodedFrames, long pcmSamples, int sampleRate,
                               int channels, boolean cancelled) {}
}
