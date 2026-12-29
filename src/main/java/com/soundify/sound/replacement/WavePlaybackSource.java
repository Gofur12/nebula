package com.soundify.sound.replacement;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Path;
import javax.sound.sampled.AudioFormat;

/** Decoded WAV playback source, independent of Minecraft's sound engine. */
final class WavePlaybackSource implements AutoCloseable {
    private final PcmPlaybackBuffer buffer;

    private WavePlaybackSource(DecodedAudioData data, boolean loop) {
        buffer = new PcmPlaybackBuffer(data, loop);
    }

    static WavePlaybackSource open(Path path, boolean loop) throws IOException {
        return new WavePlaybackSource(WaveAudioDecoder.decode(path), loop);
    }

    static WavePlaybackSource openTrimmed(Path path, boolean loop, float start, float end,
                                          float fadeInSeconds, float fadeOutSeconds) throws IOException {
        DecodedAudioData decoded = WaveAudioDecoder.decode(path);
        return new WavePlaybackSource(PcmTrim.apply(decoded, start, end, fadeInSeconds, fadeOutSeconds), loop);
    }

    AudioFormat format() {
        return buffer.format();
    }

    ByteBuffer read(int requestedBytes) {
        int frame = format().getFrameSize();
        int capacity = Math.max(frame, requestedBytes - requestedBytes % frame);
        ByteBuffer result = ByteBuffer.allocateDirect(capacity).order(ByteOrder.LITTLE_ENDIAN);
        buffer.read(result);
        result.flip();
        return result;
    }

    @Override public void close() {
        buffer.close();
    }
}
