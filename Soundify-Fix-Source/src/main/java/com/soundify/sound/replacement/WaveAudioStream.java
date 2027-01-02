package com.soundify.sound.replacement;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Path;
import javax.sound.sampled.AudioFormat;
import net.minecraft.client.sounds.AudioStream;

/** Minecraft audio-stream adapter for prepared local WAV files. */
public final class WaveAudioStream implements AudioStream {
    private final WavePlaybackSource source;
    private boolean closed;

    private WaveAudioStream(WavePlaybackSource source) {
        this.source = source;
    }

    public static WaveAudioStream open(Path path, boolean loop) throws IOException {
        return new WaveAudioStream(WavePlaybackSource.open(path, loop));
    }

    @Override
    public AudioFormat getFormat() {
        return source.format();
    }

    @Override
    public synchronized ByteBuffer read(int requestedBytes) {
        if (closed || requestedBytes <= 0) return ByteBuffer.allocateDirect(0);
        return source.read(requestedBytes);
    }

    @Override
    public synchronized void close() {
        if (!closed) {
            closed = true;
            source.close();
        }
    }
}
